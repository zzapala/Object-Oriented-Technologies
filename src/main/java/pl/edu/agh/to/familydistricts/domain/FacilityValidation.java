package pl.edu.agh.to.familydistricts.domain;

import java.util.Objects;

/** Wspólne warunki poprawności żłobków i klubów dziecięcych. */
final class FacilityValidation {

  private FacilityValidation() {}

  static void requireValid(String name, Address address, int places) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("name nie może być puste");
    }
    Objects.requireNonNull(address, "address");
    if (places < 0) {
      throw new IllegalArgumentException("places nie może być ujemne: " + places);
    }
  }
}
