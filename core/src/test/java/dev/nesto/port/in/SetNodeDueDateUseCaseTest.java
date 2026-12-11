package dev.nesto.port.in;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.nesto.domain.NodeMother;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SetNodeDueDateUseCaseTest {

  @Nested
  @DisplayName("SetNodeDueDateUseCase.Command")
  class CommandConstructor {

    @Test
    @DisplayName("should reject null nodeId")
    void should_reject_null_node_id() {
      assertThatNullPointerException()
          .isThrownBy(() -> new SetNodeDueDateUseCase.Command(null, Optional.empty()));
    }

    @Test
    @DisplayName("should reject null due date")
    void should_reject_null_due_date() {
      assertThatNullPointerException()
          .isThrownBy(() -> new SetNodeDueDateUseCase.Command(NodeMother.NODE_ID, null));
    }
  }
}
