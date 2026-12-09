package dev.nesto.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Node {

  public enum Status {
    UNTRACKED,
    OPEN,
    IN_PROGRESS,
    DONE
  }

  @EqualsAndHashCode.Include private final NodeId id;
  private final String name;
  private final String description;

  @Getter(AccessLevel.NONE)
  private final NodeId parentId;

  private final Position position;

  @Getter(AccessLevel.NONE)
  private final CreatedAt createdAt;

  @Getter(AccessLevel.NONE)
  private final UpdatedAt updatedAt;

  @Getter(AccessLevel.NONE)
  private final DeletedAt deletedAt;

  private final Status status;

  @Getter(AccessLevel.NONE)
  private final CompletedAt completedAt;

  @Getter(AccessLevel.NONE)
  private final DueDate dueDate;

  // How each mutator copies the node, reached only through the private toBuilder():
  // builderMethodName = "" drops the static builder(), so create and reconstitute keep calling
  // this constructor, and a parameter added here breaks the compile at both (ADR 007)
  @Builder(toBuilder = true, access = AccessLevel.PRIVATE, builderMethodName = "")
  private Node(
      NodeId id,
      String name,
      String description,
      NodeId parentId,
      Position position,
      CreatedAt createdAt,
      UpdatedAt updatedAt,
      DeletedAt deletedAt,
      Status status,
      CompletedAt completedAt,
      DueDate dueDate) {
    this.id = Objects.requireNonNull(id, "id must not be null");
    this.name = Objects.requireNonNull(name, "name must not be null");
    if (name.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    this.description = description;
    this.parentId = parentId;
    this.position = Objects.requireNonNull(position, "position must not be null");
    this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    this.deletedAt = deletedAt;
    this.status = Objects.requireNonNull(status, "status must not be null");
    this.completedAt = completedAt;
    this.dueDate = dueDate;
    if (parentId != null && parentId.equals(id)) {
      throw new IllegalArgumentException("parentId must not equal id");
    }
  }

  public Optional<NodeId> getParentId() {
    return Optional.ofNullable(parentId);
  }

  public Instant getCreatedAt() {
    return createdAt.value();
  }

  public Instant getUpdatedAt() {
    return updatedAt.value();
  }

  public Optional<Instant> getDeletedAt() {
    return Optional.ofNullable(deletedAt).map(DeletedAt::value);
  }

  public Optional<Instant> getCompletedAt() {
    return Optional.ofNullable(completedAt).map(CompletedAt::value);
  }

  public Optional<Instant> getDueDate() {
    return Optional.ofNullable(dueDate).map(DueDate::value);
  }

  public static Node create(
      NodeId id,
      String name,
      String description,
      Optional<NodeId> parentId,
      Position position,
      Instant now) {
    Objects.requireNonNull(parentId, "parentId must not be null");
    Objects.requireNonNull(now, "now must not be null");

    return new Node(
        id,
        name,
        description,
        parentId.orElse(null),
        position,
        CreatedAt.of(now),
        UpdatedAt.of(now),
        null,
        Status.UNTRACKED,
        null,
        null);
  }

  public Node withName(String newName, Instant now) {
    Objects.requireNonNull(newName, "name must not be null");
    Objects.requireNonNull(now, "now must not be null");
    if (newName.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }

    if (Objects.equals(newName, this.name)) {
      return this;
    }

    return toBuilder().name(newName).updatedAt(UpdatedAt.of(now)).build();
  }

  public Node withDescription(String newDescription, Instant now) {
    Objects.requireNonNull(now, "now must not be null");

    if (Objects.equals(newDescription, this.description)) {
      return this;
    }

    return toBuilder().description(newDescription).updatedAt(UpdatedAt.of(now)).build();
  }

  public Node withPosition(Position newPosition, Instant now) {
    Objects.requireNonNull(newPosition, "position must not be null");
    Objects.requireNonNull(now, "now must not be null");

    if (newPosition.equals(this.position)) {
      return this;
    }

    return toBuilder().position(newPosition).updatedAt(UpdatedAt.of(now)).build();
  }

  public Node withStatus(Status newStatus, Instant now) {
    Objects.requireNonNull(newStatus, "status must not be null");
    Objects.requireNonNull(now, "now must not be null");

    if (newStatus == this.status) {
      return this;
    }

    return toBuilder()
        .status(newStatus)
        .completedAt(newStatus == Status.DONE ? CompletedAt.of(now) : null)
        .updatedAt(UpdatedAt.of(now))
        .build();
  }

  public Node withDueDate(Optional<Instant> newDueDate, Instant now) {
    Objects.requireNonNull(newDueDate, "dueDate must not be null");
    Objects.requireNonNull(now, "now must not be null");

    if (newDueDate.equals(getDueDate())) {
      return this;
    }

    return toBuilder()
        .dueDate(newDueDate.map(DueDate::of).orElse(null))
        .updatedAt(UpdatedAt.of(now))
        .build();
  }

  public static Node reconstitute(
      NodeId id,
      String name,
      String description,
      NodeId parentId,
      Position position,
      CreatedAt createdAt,
      UpdatedAt updatedAt,
      DeletedAt deletedAt,
      Status status,
      CompletedAt completedAt,
      DueDate dueDate) {

    return new Node(
        id,
        name,
        description,
        parentId,
        position,
        createdAt,
        updatedAt,
        deletedAt,
        status,
        completedAt,
        dueDate);
  }
}
