package dev.nesto.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CompletedAtTest {

  @Nested
  @DisplayName("CompletedAt.of")
  class Of {

    @Test
    @DisplayName("should wrap the instant")
    void should_wrap_the_instant() {
      var instant = Instant.parse("2026-01-01T10:00:00Z");

      assertThat(CompletedAt.of(instant).value()).isEqualTo(instant);
    }

    @Test
    @DisplayName("should reject null values")
    void should_reject_null_values() {
      assertThatNullPointerException()
          .isThrownBy(() -> CompletedAt.of(null))
          .withMessage("CompletedAt must not be null");
    }
  }
}
