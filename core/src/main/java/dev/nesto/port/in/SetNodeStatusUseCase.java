package dev.nesto.port.in;

import dev.nesto.domain.Node;
import dev.nesto.domain.NodeId;
import java.util.Objects;

public interface SetNodeStatusUseCase {

  void setNodeStatus(Command command);

  record Command(NodeId nodeId, Node.Status status) {

    public Command {
      Objects.requireNonNull(nodeId, "nodeId must not be null");
      Objects.requireNonNull(status, "status must not be null");
    }
  }
}
