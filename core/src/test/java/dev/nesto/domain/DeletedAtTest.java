package dev.nesto.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DeletedAtTest {

  @Nested
  @DisplayName("DeletedAt.of")
  class Of {

    @Test
    @DisplayName("should wrap the instant")
    void should_wrap_the_instant() {
      var instant = Instant.parse("2026-01-01T10:00:00Z");

      assertThat(DeletedAt.of(instant).value()).isEqualTo(instant);
    }

    @Test
    @DisplayName("should reject null values")
    void should_reject_null_values() {
      assertThatNullPointerException()
          .isThrownBy(() -> DeletedAt.of(null))
          .withMessage("DeletedAt must not be null");
    }
  }
}
