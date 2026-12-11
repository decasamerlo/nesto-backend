package dev.nesto.application;

import dev.nesto.domain.Node;
import dev.nesto.domain.NodeId;
import dev.nesto.port.in.GetNodeStatusSummaryQuery;
import dev.nesto.port.in.SetNodeDueDateUseCase;
import dev.nesto.port.in.SetNodeStatusUseCase;
import dev.nesto.port.out.NodeRepositoryPort;
import java.time.Clock;
import java.util.NoSuchElementException;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class NodeApplicationService
    implements SetNodeStatusUseCase, SetNodeDueDateUseCase, GetNodeStatusSummaryQuery {

  private final NodeRepositoryPort repository;
  private final Clock clock;

  @Override
  public void setNodeStatus(SetNodeStatusUseCase.Command command) {
    Objects.requireNonNull(command, "command must not be null");
    Node node = getNode(command.nodeId());
    repository.save(node.withStatus(command.status(), clock.instant()));
  }

  @Override
  public void setNodeDueDate(SetNodeDueDateUseCase.Command command) {
    Objects.requireNonNull(command, "command must not be null");
    Node node = getNode(command.nodeId());
    repository.save(node.withDueDate(command.dueDate(), clock.instant()));
  }

  @Override
  public GetNodeStatusSummaryQuery.Result getNodeStatusSummary(NodeId nodeId) {
    Objects.requireNonNull(nodeId, "nodeId must not be null");

    // Called for its throw alone: listChildren matches the parent id and never checks the parent,
    // so it answers for an absent or deleted node too
    getNode(nodeId);

    var summary = new GetNodeStatusSummaryQuery.Result(0, 0, 0, 0);

    for (Node child : repository.listChildren(nodeId)) {
      summary = countInto(summary, child.getStatus());
    }

    return summary;
  }

  // A switch expression with no default: it must cover every Status, so a fifth one fails to
  // compile here instead of going uncounted, which a switch statement would allow
  private static GetNodeStatusSummaryQuery.Result countInto(
      GetNodeStatusSummaryQuery.Result counts, Node.Status status) {
    return switch (status) {
      case DONE ->
          new GetNodeStatusSummaryQuery.Result(
              counts.done() + 1, counts.inProgress(), counts.open(), counts.untracked());
      case IN_PROGRESS ->
          new GetNodeStatusSummaryQuery.Result(
              counts.done(), counts.inProgress() + 1, counts.open(), counts.untracked());
      case OPEN ->
          new GetNodeStatusSummaryQuery.Result(
              counts.done(), counts.inProgress(), counts.open() + 1, counts.untracked());
      case UNTRACKED ->
          new GetNodeStatusSummaryQuery.Result(
              counts.done(), counts.inProgress(), counts.open(), counts.untracked() + 1);
    };
  }

  private Node getNode(NodeId id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new NoSuchElementException("node %s not found".formatted(id.value())));
  }
}
