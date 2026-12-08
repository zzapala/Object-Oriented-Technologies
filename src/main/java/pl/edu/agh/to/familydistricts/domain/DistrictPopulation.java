package pl.edu.agh.to.familydistricts.domain;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Mieszkańcy zameldowani na pobyt stały w jednej dzielnicy, w jednym dniu stanu.
 *
 * @param district dzielnica
 * @param stateDate data stanu, np. 31 grudnia 2025
 * @param total liczba wszystkich mieszkańców
 * @param byAge liczba mieszkańców według wieku w latach ukończonych w dniu stanu, od 0 do
 *     najstarszego mieszkańca; wiek bez mieszkańców ma wartość 0
 */
public record DistrictPopulation(
    District district, LocalDate stateDate, int total, Map<Integer, Integer> byAge) {

  public DistrictPopulation {
    Objects.requireNonNull(district, "district");
    Objects.requireNonNull(stateDate, "stateDate");
    byAge = Collections.unmodifiableSortedMap(new TreeMap<>(byAge));
    int sum = byAge.values().stream().mapToInt(Integer::intValue).sum();
    if (sum != total) {
      throw new IllegalArgumentException(
          "suma według wieku (%d) różni się od liczby mieszkańców (%d)".formatted(sum, total));
    }
  }
}
