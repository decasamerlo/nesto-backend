package dev.nesto.adapter.out.persistence.postgresql;

import dev.nesto.domain.CompletedAt;
import dev.nesto.domain.CreatedAt;
import dev.nesto.domain.DeletedAt;
import dev.nesto.domain.DueDate;
import dev.nesto.domain.Node;
import dev.nesto.domain.NodeId;
import dev.nesto.domain.Position;
import dev.nesto.domain.UpdatedAt;
import org.springframework.stereotype.Component;

@Component
class NodePersistenceMapper {

  Node toDomain(NodeEntity entity) {
    return Node.reconstitute(
        NodeId.of(entity.getId()),
        entity.getName(),
        entity.getDescription(),
        entity.getParentId() != null ? NodeId.of(entity.getParentId()) : null,
        Position.of(entity.getPosition()),
        CreatedAt.of(entity.getCreatedAt()),
        UpdatedAt.of(entity.getUpdatedAt()),
        entity.getDeletedAt() != null ? DeletedAt.of(entity.getDeletedAt()) : null,
        entity.getStatus(),
        entity.getCompletedAt() != null ? CompletedAt.of(entity.getCompletedAt()) : null,
        entity.getDueDate() != null ? DueDate.of(entity.getDueDate()) : null);
  }
}
