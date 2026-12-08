package dev.nesto.domain;

import java.time.Instant;
import java.util.Objects;

public record UpdatedAt(Instant value) {

  public UpdatedAt {
    Objects.requireNonNull(value, "UpdatedAt must not be null");
  }

  public static UpdatedAt of(Instant value) {
    return new UpdatedAt(value);
  }
}
