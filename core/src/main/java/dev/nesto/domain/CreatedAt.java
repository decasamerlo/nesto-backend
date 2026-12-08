package dev.nesto.domain;

import java.time.Instant;
import java.util.Objects;

public record CreatedAt(Instant value) {

  public CreatedAt {
    Objects.requireNonNull(value, "CreatedAt must not be null");
  }

  public static CreatedAt of(Instant value) {
    return new CreatedAt(value);
  }
}
