package pl.edu.agh.to.familydistricts.domain;

import java.util.List;
import java.util.Objects;

/**
 * Park miejski albo kieszonkowy. Park może leżeć w kilku dzielnicach; podział jego powierzchni
 * między nie należy do przypisania do dzielnic.
 *
 * @param name nazwa
 * @param kind park miejski albo kieszonkowy, według tabeli źródłowej
 * @param type rodzaj parku
 * @param districts dzielnice, w których leży park, bez powtórzeń, w kolejności numerów
 * @param areaHa powierzchnia w hektarach
 */
public record Park(
    String name, ParkKind kind, ParkType type, List<District> districts, double areaHa) {

  public Park {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("name nie może być puste");
    }
    Objects.requireNonNull(kind, "kind");
    Objects.requireNonNull(type, "type");
    districts = districts.stream().distinct().sorted().toList();
    if (districts.isEmpty()) {
      throw new IllegalArgumentException("park " + name + " nie ma żadnej dzielnicy");
    }
    if (!(areaHa > 0)) {
      throw new IllegalArgumentException("powierzchnia parku " + name + " musi być dodatnia");
    }
  }
}
