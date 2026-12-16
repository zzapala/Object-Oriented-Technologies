package pl.edu.agh.to.familydistricts.domain;

import java.util.Objects;

final class FacilityValidation {

  private FacilityValidation() {}

  static void requireValid(String name, Address address, int places) {
    if (name == null || name.isBlank()) {
      throw new InvalidRecordException("name nie może być puste");
    }
    Objects.requireNonNull(address, "address");
    if (places < 0) {
      throw new InvalidRecordException("places nie może być ujemne: " + places);
    }
  }
}
