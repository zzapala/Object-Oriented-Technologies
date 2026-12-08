package pl.edu.agh.to.familydistricts.assignment;

import java.util.Optional;

/**
 * Rekord z dołączonym położeniem, np. placówka ze zgeokodowanym adresem.
 *
 * @param record rekord źródłowy
 * @param description krótki opis do raportów, np. nazwa i adres placówki
 * @param location współrzędne w EPSG:2180; puste, gdy adresu nie udało się zgeokodować
 */
public record Located<T>(T record, String description, Optional<Point> location) {

  @Override
  public String toString() {
    return description;
  }
}
