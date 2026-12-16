package pl.edu.agh.to.familydistricts.domain;

import java.util.Arrays;

/** Publiczność placówki według kolumny {@code Publicznosc} z SIO. */
public enum Publicness {
  PUBLIC("publiczna"),
  NON_PUBLIC("niepubliczna");

  private final String sourceLabel;

  Publicness(String sourceLabel) {
    this.sourceLabel = sourceLabel;
  }

  public static Publicness fromSourceLabel(String label) {
    return Arrays.stream(values())
        .filter(publicness -> publicness.sourceLabel.equalsIgnoreCase(label.strip()))
        .findFirst()
        .orElseThrow(
            () ->
                new InvalidRecordException(
                    "nieznana wartość „%s”, oczekiwano „publiczna” albo „niepubliczna”"
                        .formatted(label)));
  }
}
