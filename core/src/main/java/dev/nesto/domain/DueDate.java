package dev.nesto.domain;

import java.time.Instant;
import java.util.Objects;

public record DueDate(Instant value) {

  public DueDate {
    Objects.requireNonNull(value, "DueDate must not be null");
  }

  public static DueDate of(Instant value) {
    return new DueDate(value);
  }
}
