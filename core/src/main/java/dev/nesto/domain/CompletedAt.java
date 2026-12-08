package dev.nesto.domain;

import java.time.Instant;
import java.util.Objects;

public record CompletedAt(Instant value) {

  public CompletedAt {
    Objects.requireNonNull(value, "CompletedAt must not be null");
  }

  public static CompletedAt of(Instant value) {
    return new CompletedAt(value);
  }
}
