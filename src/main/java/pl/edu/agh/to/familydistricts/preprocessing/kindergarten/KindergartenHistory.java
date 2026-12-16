package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import pl.edu.agh.to.familydistricts.domain.Rspo;

/**
 * Wszystkie lata szkolne jednego przedszkola, przed połączeniem w jeden rekord.
 *
 * @param years wpisy według roku szkolnego, od najstarszego
 * @param allSchoolYears wszystkie lata szkolne obecne w przetwarzanych zbiorach
 */
record KindergartenHistory(
    Rspo rspo, SortedMap<String, KindergartenEntry> years, List<String> allSchoolYears) {

  private static final String LABEL_PREFIX = "RSPO ";

  /**
   * Kolejność uwag: najpierw przedszkola według numeru RSPO, potem pozostałe identyfikatory, np.
   * {@code 2024/25, wiersz 3}.
   */
  static final Comparator<String> LABEL_ORDER =
      Comparator.comparing(
              (String label) -> rspoInLabel(label).orElse(null),
              Comparator.nullsLast(Comparator.naturalOrder()))
          .thenComparing(Comparator.naturalOrder());

  KindergartenHistory {
    years = Collections.unmodifiableSortedMap(new TreeMap<>(years));
    allSchoolYears = List.copyOf(allSchoolYears);
  }

  /** Identyfikator rekordu w uwagach, np. {@code RSPO 6577}. */
  static String label(Rspo rspo) {
    return LABEL_PREFIX + rspo;
  }

  String label() {
    return label(rspo);
  }

  KindergartenEntry latest() {
    return years.get(years.lastKey());
  }

  private static Optional<Rspo> rspoInLabel(String label) {
    return label.startsWith(LABEL_PREFIX)
        ? Rspo.parse(label.substring(LABEL_PREFIX.length()))
        : Optional.empty();
  }
}
