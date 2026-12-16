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
      throw new InvalidRecordException("name nie może być puste");
    }
    Objects.requireNonNull(type, "type");
    districts = districts.stream().distinct().sorted().toList();
    if (districts.isEmpty()) {
      throw new InvalidRecordException("park " + name + " nie ma żadnej dzielnicy");
    }
    if (!(areaHa > 0)) {
      throw new InvalidRecordException("powierzchnia parku " + name + " musi być dodatnia");
    }
  }
}
