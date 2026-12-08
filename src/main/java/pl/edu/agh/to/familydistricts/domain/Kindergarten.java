package pl.edu.agh.to.familydistricts.domain;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Placówka wychowania przedszkolnego z SIO, połączona po numerze RSPO ze wszystkich lat szkolnych.
 * Nazwa i adres pochodzą z najnowszego roku, w którym placówka występuje.
 *
 * @param rspo numer w Rejestrze Szkół i Placówek Oświatowych
 * @param name nazwa placówki
 * @param type rodzaj placówki
 * @param publicFacility czy placówka jest publiczna
 * @param special czy placówka jest specjalna
 * @param address adres
 * @param years dane według roku szkolnego, np. {@code 2024/25}
 */
public record Kindergarten(
    String rspo,
    String name,
    KindergartenType type,
    boolean publicFacility,
    boolean special,
    Address address,
    Map<String, KindergartenYear> years) {

  public Kindergarten {
    Objects.requireNonNull(rspo, "rspo");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(address, "address");
    years = Collections.unmodifiableSortedMap(new TreeMap<>(years));
    if (years.isEmpty()) {
      throw new IllegalArgumentException(
          "przedszkole RSPO " + rspo + " nie ma danych z żadnego roku");
    }
  }
}
