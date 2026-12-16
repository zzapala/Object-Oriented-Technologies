package pl.edu.agh.to.familydistricts.domain;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Placówka wychowania przedszkolnego z SIO, połączona po numerze RSPO ze wszystkich lat szkolnych.
 * Nazwa i adres pochodzą z najnowszego roku, w którym placówka występuje.
 *
 * @param rspo numer w Rejestrze Szkół i Placówek Oświatowych
 * @param years dane według roku szkolnego, np. {@code 2024/25}
 */
public record Kindergarten(
    Rspo rspo,
    String name,
    KindergartenType type,
    Publicness publicness,
    boolean special,
    Address address,
    Map<String, KindergartenYear> years)
    implements Facility {

  public Kindergarten {
    Objects.requireNonNull(rspo, "rspo");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(publicness, "publicness");
    Objects.requireNonNull(address, "address");
    years = Collections.unmodifiableSortedMap(new TreeMap<>(years));
    if (years.isEmpty()) {
      throw new InvalidRecordException(
          "przedszkole RSPO " + rspo + " nie ma danych z żadnego roku");
    }
  }

  /** Liczba miejsc w najnowszym roku szkolnym. */
  @Override
  public int places() {
    SortedMap<String, KindergartenYear> byYear = (SortedMap<String, KindergartenYear>) years;
    return byYear.get(byYear.lastKey()).places();
  }

  @Override
  public String label() {
    return "RSPO %s %s".formatted(rspo, name);
  }
}
