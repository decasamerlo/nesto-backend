package dev.nesto.adapter.out.persistence.inmemory;

import dev.nesto.domain.CompletedAt;
import dev.nesto.domain.CreatedAt;
import dev.nesto.domain.DeletedAt;
import dev.nesto.domain.DueDate;
import dev.nesto.domain.Node;
import dev.nesto.domain.NodeId;
import dev.nesto.domain.UpdatedAt;
import dev.nesto.port.out.NodeRepositoryPort;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class NodeInMemoryRepository implements NodeRepositoryPort {

  private static final Predicate<Node> ACTIVE = node -> node.getDeletedAt().isEmpty();
  private final Map<NodeId, Node> nodes = new HashMap<>();

  @Override
  public void save(Node node) {
    if (node.getDeletedAt().isPresent()) {
      throw new IllegalArgumentException("node must not have deletedAt");
    }

    if (node.getParentId().isPresent() && !nodes.containsKey(node.getParentId().get())) {
      throw new IllegalStateException("parentId not found");
    }

    Node stored = nodes.get(node.getId());

    if (stored != null && stored.getDeletedAt().isPresent()) {
      throw new IllegalStateException("node must not be deleted");
    }

    put(stored == null ? node : withCreatedAt(node, stored.getCreatedAt()));
  }

  @Override
  public Optional<Node> findById(NodeId id) {
    return Optional.ofNullable(nodes.get(id)).filter(ACTIVE);
  }

  @Override
  public List<Node> listRoots() {
    return sortedByPosition(ACTIVE.and(n -> n.getParentId().isEmpty()));
  }

  @Override
  public List<Node> listChildren(NodeId parentId) {
    return sortedByPosition(ACTIVE.and(n -> n.getParentId().filter(parentId::equals).isPresent()));
  }

  @Override
  public int softDeleteSubtree(NodeId rootId, Instant deletedAt) {
    Objects.requireNonNull(deletedAt, "deletedAt must not be null");
    List<Node> toStamp = subtreeOf(rootId).stream().filter(ACTIVE).toList();
    toStamp.forEach(node -> put(withDeletedAt(node, deletedAt)));
    return toStamp.size();
  }

  @Override
  public int restoreSubtree(NodeId rootId, Instant deletedAt) {
    Objects.requireNonNull(deletedAt, "deletedAt must not be null");
    List<Node> toClear =
        subtreeOf(rootId).stream()
            .filter(n -> n.getDeletedAt().filter(deletedAt::equals).isPresent())
            .toList();
    toClear.forEach(node -> put(withDeletedAt(node, null)));
    return toClear.size();
  }

  @Override
  public Optional<Node> findDeletedById(NodeId id) {
    return Optional.ofNullable(nodes.get(id)).filter(ACTIVE.negate());
  }

  private List<Node> sortedByPosition(Predicate<Node> predicate) {
    return nodes.values().stream()
        .filter(predicate)
        // NodeId's order, by code point, as COLLATE "C" orders id in Postgres
        .sorted(Comparator.comparing(Node::getPosition).thenComparing(Node::getId))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  private List<Node> allChildrenOf(NodeId parentId) {
    return nodes.values().stream()
        .filter(node -> node.getParentId().filter(parentId::equals).isPresent())
        .toList();
  }

  private List<Node> subtreeOf(NodeId rootId) {
    Node root = nodes.get(rootId);
    if (root == null) {
      return List.of();
    }

    List<Node> subtree = new ArrayList<>();
    Queue<Node> pending = new ArrayDeque<>();
    pending.add(root);

    while (!pending.isEmpty()) {
      Node current = pending.remove();
      subtree.add(current);
      pending.addAll(allChildrenOf(current.getId()));
    }

    return subtree;
  }

  private static Node withCreatedAt(Node node, Instant createdAt) {
    return Node.reconstitute(
        node.getId(),
        node.getName(),
        node.getDescription(),
        node.getParentId().orElse(null),
        node.getPosition(),
        CreatedAt.of(createdAt),
        UpdatedAt.of(node.getUpdatedAt()),
        node.getDeletedAt().map(DeletedAt::of).orElse(null),
        node.getStatus(),
        node.getCompletedAt().map(CompletedAt::of).orElse(null),
        node.getDueDate().map(DueDate::of).orElse(null));
  }

  private static Node withDeletedAt(Node node, Instant deletedAt) {
    return Node.reconstitute(
        node.getId(),
        node.getName(),
        node.getDescription(),
        node.getParentId().orElse(null),
        node.getPosition(),
        CreatedAt.of(node.getCreatedAt()),
        UpdatedAt.of(node.getUpdatedAt()),
        deletedAt != null ? DeletedAt.of(deletedAt) : null,
        node.getStatus(),
        node.getCompletedAt().map(CompletedAt::of).orElse(null),
        node.getDueDate().map(DueDate::of).orElse(null));
  }

  private void put(Node node) {
    nodes.put(node.getId(), node);
  }
}
