package pl.edu.agh.to.familydistricts.domain;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dane przedszkola z jednego roku szkolnego.
 *
 * @param places liczba miejsc
 * @param groups liczba oddziałów
 * @param children liczba dzieci
 * @param childrenByAge liczba dzieci według wieku w latach (2–9); wiek bez dzieci ma wartość 0
 */
public record KindergartenYear(
    int places, int groups, int children, Map<Integer, Integer> childrenByAge) {

  public KindergartenYear {
    requireNonNegative(places, "places");
    requireNonNegative(groups, "groups");
    requireNonNegative(children, "children");
    childrenByAge = Collections.unmodifiableSortedMap(new TreeMap<>(childrenByAge));
    childrenByAge.forEach((age, count) -> requireNonNegative(count, "childrenByAge." + age));
  }

  private static void requireNonNegative(int value, String name) {
    if (value < 0) {
      throw new IllegalArgumentException(name + " nie może być ujemne: " + value);
    }
  }
}
