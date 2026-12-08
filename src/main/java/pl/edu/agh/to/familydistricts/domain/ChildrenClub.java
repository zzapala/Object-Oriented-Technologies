package pl.edu.agh.to.familydistricts.domain;

/**
 * Klub dziecięcy z portalu UMK.
 *
 * @param name nazwa
 * @param address adres
 * @param places liczba miejsc
 */
public record ChildrenClub(String name, Address address, int places) {

  public ChildrenClub {
    FacilityValidation.requireValid(name, address, places);
  }
}
