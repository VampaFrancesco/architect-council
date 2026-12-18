package it.univaq.architectures.council.debate;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.event.KeyValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static it.univaq.architectures.council.debate.DebateMessage.Type.CRITIQUE;
import static it.univaq.architectures.council.debate.DebateMessage.Type.DECISION;
import static it.univaq.architectures.council.debate.DebateMessage.Type.PROPOSAL;
import static it.univaq.architectures.council.debate.DebateMessage.Type.REVISION;
import static it.univaq.architectures.council.debate.DebateMessage.Type.VOTE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class BlackboardTests {

	private static final Instant TIMESTAMP = Instant.parse("2026-12-18T12:00:00Z");
	private static final DebateMessage.Sender SENDER = new DebateMessage.Sender("agent-1", "fake-model");
	private static final DebateMessage.Proposal DETAILS =
			new DebateMessage.Proposal("relational-db", "Transactions are required",
					List.of("Additional schema migrations"), List.of("Single write leader"));

	@Autowired
	private Blackboard blackboard;

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void recordsAllMessageTypesInOrderWithinTheirTrace() {
		UUID traceId = UUID.randomUUID();
		DebateMessage proposal = message(traceId, 1, PROPOSAL, null, DETAILS);
		DebateMessage critique = message(traceId, 2, CRITIQUE, proposal.id(), null);
		DebateMessage revision = message(traceId, 2, REVISION, critique.id(), DETAILS);
		DebateMessage vote = message(traceId, 2, VOTE, revision.id(), null);
		DebateMessage decision = message(traceId, 2, DECISION, vote.id(), null);
		DebateMessage otherTrace = message(UUID.randomUUID(), 1, PROPOSAL, null, DETAILS);

		List.of(proposal, otherTrace, critique, revision, vote, decision).forEach(blackboard::append);

		assertThat(blackboard.history(traceId)).containsExactly(proposal, critique, revision, vote, decision);
		assertThat(blackboard.history(otherTrace.traceId())).containsExactly(otherTrace);
	}

	@Test
	void rejectsInvalidFieldsAndLogsOnlyIdentifiersAndReasons() {
		DebateMessage invalid = new DebateMessage(UUID.randomUUID(), UUID.randomUUID(),
				new DebateMessage.Sender("agent-1", ""), List.of(), 0, PROPOSAL, "private debate text",
				Arrays.asList("private-source", null), new BigDecimal("1.1"), null, null, DETAILS);
		Logger logger = (Logger) LoggerFactory.getLogger(Blackboard.class);
		ListAppender<ILoggingEvent> appender = new ListAppender<>();
		appender.start();
		logger.addAppender(appender);
		try {
			assertThatIllegalArgumentException().isThrownBy(() -> blackboard.append(invalid))
					.withMessageContainingAll("sender.model", "recipients", "round", "citations",
							"confidence", "timestamp");
		} finally {
			logger.detachAppender(appender);
			appender.stop();
		}

		assertThat(blackboard.history(invalid.traceId())).isEmpty();
		assertThat(appender.list).singleElement().satisfies(event -> {
			assertThat(event.getLevel()).isEqualTo(Level.WARN);
			assertThat(event.getFormattedMessage())
					.startsWith("Debate message rejected")
					.contains(invalid.traceId().toString(), invalid.id().toString(), "sender.model")
					.doesNotContain("private");
			assertThat(event.getKeyValuePairs()).extracting(pair -> pair.key)
					.containsExactly("traceId", "messageId", "reason");
			assertThat(event.getKeyValuePairs()).extracting(pair -> pair.value)
					.contains(invalid.traceId(), invalid.id());
			assertThat(event.getKeyValuePairs().stream().map(KeyValuePair::toString))
					.noneMatch(pair -> pair.contains("private"));
		});
	}

	@Test
	void enforcesProposalDetailsForProposalsAndRevisions() {
		UUID traceId = UUID.randomUUID();
		DebateMessage.Proposal incomplete =
				new DebateMessage.Proposal("", "Reason", List.of(), List.of());

		assertThatIllegalArgumentException()
				.isThrownBy(() -> blackboard.append(message(traceId, 1, PROPOSAL, null, null)))
				.withMessageContaining("proposal is required");
		assertThatIllegalArgumentException()
				.isThrownBy(() -> blackboard.append(message(traceId, 2, REVISION, null, incomplete)))
				.withMessageContaining("proposal.option");
		assertThatIllegalArgumentException()
				.isThrownBy(() -> blackboard.append(message(traceId, 2, CRITIQUE, null, DETAILS)))
				.withMessageContaining("proposal is only allowed");
		assertThat(blackboard.history(traceId)).isEmpty();
	}

	@Test
	void rejectsDuplicatesAndRepliesOutsideTheExistingHistory() {
		UUID traceId = UUID.randomUUID();
		DebateMessage proposal = message(traceId, 2, PROPOSAL, null, DETAILS);
		blackboard.append(proposal);

		assertThatIllegalArgumentException().isThrownBy(() -> blackboard.append(proposal))
				.withMessageContaining("id already exists");
		assertThatIllegalArgumentException()
				.isThrownBy(() -> blackboard.append(message(UUID.randomUUID(), 2, CRITIQUE, proposal.id(), null)))
				.withMessageContaining("replyTo");
		assertThatIllegalArgumentException()
				.isThrownBy(() -> blackboard.append(message(traceId, 1, CRITIQUE, proposal.id(), null)))
				.withMessageContaining("replyTo");
		assertThat(blackboard.history(traceId)).containsExactly(proposal);
	}

	@Test
	void keepsTheValidatedHistoryImmutable() {
		UUID traceId = UUID.randomUUID();
		List<String> recipients = new ArrayList<>(List.of("chair"));
		DebateMessage vote = new DebateMessage(UUID.randomUUID(), traceId, SENDER, recipients,
				2, VOTE, "Support the proposed option", List.of(), BigDecimal.ONE, TIMESTAMP, null, null);
		blackboard.append(vote);
		recipients.clear();

		assertThat(blackboard.history(traceId).getFirst().recipients()).containsExactly("chair");
		assertThatThrownBy(() -> blackboard.history(traceId).clear()).isInstanceOf(UnsupportedOperationException.class);
	}

	@Test
	void serializesTheFixedEnvelopeAndRoundTripsMessages() throws Exception {
		UUID traceId = UUID.randomUUID();
		DebateMessage proposal = message(traceId, 1, PROPOSAL, null, DETAILS);
		DebateMessage critique = message(traceId, 2, CRITIQUE, proposal.id(), null);

		try (InputStream schemaFile = getClass().getResourceAsStream("/schemas/debate-message.schema.json")) {
			assertThat(schemaFile).isNotNull();
			JsonNode required = jsonMapper.readTree(schemaFile).get("required");
			for (DebateMessage message : List.of(proposal, critique)) {
				String serialized = jsonMapper.writeValueAsString(message);
				JsonNode json = jsonMapper.readTree(serialized);
				assertThat(json.size()).isEqualTo(required.size());
				for (JsonNode field : required) {
					assertThat(json.has(field.asString())).as("JSON field %s", field.asString()).isTrue();
				}
				assertThat(json.get("timestamp").asString()).isEqualTo(TIMESTAMP.toString());
				assertThat(jsonMapper.readValue(serialized, DebateMessage.class)).isEqualTo(message);
			}
		}
	}

	private static DebateMessage message(UUID traceId, int round, DebateMessage.Type type, UUID replyTo,
			DebateMessage.Proposal proposal) {
		return new DebateMessage(UUID.randomUUID(), traceId, SENDER, List.of("chair"), round,
				type, "Consider the transaction requirements", List.of(), BigDecimal.ONE, TIMESTAMP, replyTo, proposal);
	}
}
