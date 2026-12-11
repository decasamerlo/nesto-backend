package dev.nesto.port.in;

import dev.nesto.domain.NodeId;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public interface SetNodeDueDateUseCase {

  void setNodeDueDate(Command command);

  record Command(NodeId nodeId, Optional<Instant> dueDate) {

    public Command {
      Objects.requireNonNull(nodeId, "nodeId must not be null");
      Objects.requireNonNull(dueDate, "dueDate must not be null");
    }
  }
}
