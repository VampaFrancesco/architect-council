package it.univaq.architectures.council.debate;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class Blackboard {

	private static final Logger LOGGER = LoggerFactory.getLogger(Blackboard.class);

	private final Validator validator;
	private final Map<UUID, Map<UUID, DebateMessage>> messagesByTrace = new HashMap<>();

	public Blackboard(Validator validator) {
		this.validator = validator;
	}

	public synchronized void append(DebateMessage message) {
		if (message == null) {
			throw rejected(null, null, "message is required");
		}

		String violations = validator.validate(message).stream()
				.map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
				.sorted()
				.collect(Collectors.joining(", "));
		if (!violations.isEmpty()) {
			throw rejected(message.traceId(), message.id(), violations);
		}

		boolean requiresProposal = message.type() == DebateMessage.Type.PROPOSAL
				|| message.type() == DebateMessage.Type.REVISION;
		if (requiresProposal && message.proposal() == null) {
			throw rejected(message.traceId(), message.id(), "proposal is required for PROPOSAL and REVISION");
		}
		if (!requiresProposal && message.proposal() != null) {
			throw rejected(message.traceId(), message.id(), "proposal is only allowed for PROPOSAL and REVISION");
		}

		Map<UUID, DebateMessage> history = messagesByTrace.getOrDefault(message.traceId(), Map.of());
		if (history.containsKey(message.id())) {
			throw rejected(message.traceId(), message.id(), "message id already exists in this trace");
		}
		if (message.replyTo() != null) {
			DebateMessage parent = history.get(message.replyTo());
			if (parent == null || parent.round() > message.round()) {
				throw rejected(message.traceId(), message.id(),
						"replyTo must reference a recorded message in this trace at this round or earlier");
			}
		}

		messagesByTrace.computeIfAbsent(message.traceId(), traceId -> new LinkedHashMap<>())
				.put(message.id(), message);
	}

	public synchronized List<DebateMessage> history(UUID traceId) {
		return List.copyOf(messagesByTrace.getOrDefault(traceId, Map.of()).values());
	}

	private static IllegalArgumentException rejected(UUID traceId, UUID messageId, String reason) {
		LOGGER.atWarn()
				.addKeyValue("traceId", traceId)
				.addKeyValue("messageId", messageId)
				.addKeyValue("reason", reason)
				.log("Debate message rejected traceId={} messageId={} reason={}", traceId, messageId, reason);
		return new IllegalArgumentException(reason);
	}
}
