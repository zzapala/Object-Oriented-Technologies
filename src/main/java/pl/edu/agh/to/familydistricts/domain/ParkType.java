package pl.edu.agh.to.familydistricts.domain;

import java.util.Arrays;

public enum ParkType {
  PARK("Park"),
  RIVER_PARK("Park rzeczny"),
  FORT_PARK("Park na terenie fortecznym"),
  ECOLOGICAL_PARK("Park ekologiczny"),
  COMMONS("Park typu błonia (łąka publiczna)"),
  MEADOW("Łąka"),
  SQUARE("Skwer"),
  GREEN_AREA("Zieleńce");

  private final String sourceLabel;

  ParkType(String sourceLabel) {
    this.sourceLabel = sourceLabel;
  }

  public static ParkType fromSourceLabel(String label) {
    return Arrays.stream(values())
        .filter(type -> type.sourceLabel.equalsIgnoreCase(label.strip()))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("nieznany typ parku: " + label));
  }
}
