package pl.edu.agh.to.familydistricts.domain;

/** Placówka opieki nad dziećmi: ma nazwę, adres i liczbę miejsc. */
public sealed interface Facility permits Kindergarten, Nursery, ChildrenClub {

  String name();

  Address address();

  int places();

  /** Krótki identyfikator do raportów; domyślnie nazwa placówki. */
  default String label() {
    return name();
  }

  /** Opis do raportów: identyfikator i adres, np. {@code Klub (Lea 108, 30-147)}. */
  default String description() {
    Address address = address();
    return "%s (%s %s, %s)"
        .formatted(label(), address.street(), address.building(), address.postalCode());
  }
}
