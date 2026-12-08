package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Wszystkie lata szkolne jednego przedszkola, przed połączeniem w jeden rekord.
 *
 * @param rspo numer RSPO
 * @param years wpisy według roku szkolnego, od najstarszego
 * @param allSchoolYears wszystkie lata szkolne obecne w przetwarzanych zbiorach
 */
record KindergartenHistory(
    String rspo, SortedMap<String, KindergartenEntry> years, List<String> allSchoolYears) {

  KindergartenHistory {
    years = Collections.unmodifiableSortedMap(new TreeMap<>(years));
    allSchoolYears = List.copyOf(allSchoolYears);
  }

  /** Identyfikator rekordu w uwagach, np. {@code RSPO 6577}. */
  String label() {
    return KindergartenPreprocessor.label(rspo);
  }

  KindergartenEntry latest() {
    return years.get(years.lastKey());
  }
}
