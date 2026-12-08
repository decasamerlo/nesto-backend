package dev.nesto.domain;

import java.time.Instant;
import java.util.Objects;

public record DeletedAt(Instant value) {

  public DeletedAt {
    Objects.requireNonNull(value, "DeletedAt must not be null");
  }

  public static DeletedAt of(Instant value) {
    return new DeletedAt(value);
  }
}
