package pl.edu.agh.to.familydistricts.domain;

import java.util.Arrays;

/** Rodzaj placówki wychowania przedszkolnego według SIO. */
public enum KindergartenType {
  KINDERGARTEN("Przedszkole"),
  PRESCHOOL_CLASS_IN_PRIMARY_SCHOOL("Oddział przedszkolny w szkole podstawowej"),
  PRESCHOOL_POINT("Punkt przedszkolny");

  private final String sourceLabel;

  KindergartenType(String sourceLabel) {
    this.sourceLabel = sourceLabel;
  }

  /** Rodzaj odpowiadający wartości kolumny {@code TypPodmiotu} z SIO. */
  public static KindergartenType fromSourceLabel(String label) {
    return Arrays.stream(values())
        .filter(type -> type.sourceLabel.equalsIgnoreCase(label))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("nieznany typ placówki: " + label));
  }
}
