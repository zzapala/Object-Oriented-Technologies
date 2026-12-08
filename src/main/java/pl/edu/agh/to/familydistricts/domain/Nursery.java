package pl.edu.agh.to.familydistricts.domain;

import java.util.Objects;

/**
 * Żłobek z portalu UMK.
 *
 * @param name nazwa
 * @param kind rodzaj żłobka
 * @param address adres
 * @param places liczba miejsc
 */
public record Nursery(String name, NurseryKind kind, Address address, int places) {

  public Nursery {
    Objects.requireNonNull(kind, "kind");
    FacilityValidation.requireValid(name, address, places);
  }
}
