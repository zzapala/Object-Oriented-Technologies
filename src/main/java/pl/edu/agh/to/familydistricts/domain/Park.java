package pl.edu.agh.to.familydistricts.domain;

import java.util.List;
import java.util.Objects;

/**
 * Park miejski. Park może leżeć w kilku dzielnicach; podział jego powierzchni między nie należy do
 * przypisania do dzielnic.
 *
 * @param districts dzielnice, w których leży park, bez powtórzeń, w kolejności numerów
 */
public record Park(String name, ParkType type, List<District> districts, double areaHa) {

  public Park {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("name nie może być puste");
    }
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
