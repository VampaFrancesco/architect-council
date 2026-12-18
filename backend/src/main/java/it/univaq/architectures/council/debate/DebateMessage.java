package it.univaq.architectures.council.debate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record DebateMessage(
		@NotNull UUID id,
		@NotNull UUID traceId,
		@NotNull @Valid Sender sender,
		@NotEmpty List<@NotBlank String> recipients,
		@NotNull @Positive Integer round,
		@NotNull Type type,
		@NotBlank String content,
		@NotNull List<@NotBlank String> citations,
		@NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal confidence,
		@NotNull @JsonFormat(shape = JsonFormat.Shape.STRING) Instant timestamp,
		UUID replyTo,
		@Valid Proposal proposal) {

	public DebateMessage {
		recipients = immutableCopy(recipients);
		citations = immutableCopy(citations);
	}

	public enum Type {
		PROPOSAL, CRITIQUE, REVISION, VOTE, DECISION
	}

	public record Sender(@NotBlank String agentId, @NotBlank String model) {
	}

	public record Proposal(
			@NotBlank String option,
			@NotBlank String rationale,
			@NotNull List<@NotBlank String> tradeOffs,
			@NotNull List<@NotBlank String> risks) {

		public Proposal {
			tradeOffs = immutableCopy(tradeOffs);
			risks = immutableCopy(risks);
		}
	}

	private static <T> List<T> immutableCopy(List<T> values) {
		if (values == null) {
			return null;
		}
		// Preserve invalid entries until the Blackboard can log and reject them.
		return Collections.unmodifiableList(new ArrayList<>(values));
	}
}
