package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;

final class KindergartenChecks {

  static final List<KindergartenCheck> ALL =
      List.of(
          KindergartenChecks::missingSchoolYear,
          KindergartenChecks::addressChange,
          KindergartenChecks::overCapacity,
          KindergartenChecks::childrenByAgeSum);

  private KindergartenChecks() {}

  static void missingSchoolYear(KindergartenHistory history, Issues issues) {
    List<String> missing =
        history.allSchoolYears().stream()
            .filter(year -> !history.years().containsKey(year))
            .toList();
    if (!missing.isEmpty()) {
      issues.add(history.label(), "brak w roku szkolnym " + String.join(", ", missing));
    }
  }

  /** Zmiana lokalu albo kodu pocztowego nie jest zmianą miejsca, więc porównujemy tylko budynek. */
  static void addressChange(KindergartenHistory history, Issues issues) {
    Address previous = null;
    for (Map.Entry<String, KindergartenEntry> year : history.years().entrySet()) {
      Address current = year.getValue().address();
      if (previous != null && !sameBuilding(previous, current)) {
        issues.add(
            history.label(),
            "zmiana adresu w roku szkolnym %s: %s → %s"
                .formatted(year.getKey(), describe(previous), describe(current)));
      }
      previous = current;
    }
  }

  static void overCapacity(KindergartenHistory history, Issues issues) {
    history
        .years()
        .forEach(
            (schoolYear, entry) -> {
              int children = entry.year().children();
              int places = entry.year().places();
              if (children > places) {
                issues.add(
                    history.label(),
                    "%s: więcej dzieci (%d) niż miejsc (%d)"
                        .formatted(schoolYear, children, places));
              }
            });
  }

  static void childrenByAgeSum(KindergartenHistory history, Issues issues) {
    history
        .years()
        .forEach(
            (schoolYear, entry) -> {
              int children = entry.year().children();
              int sumByAge =
                  entry.year().childrenByAge().values().stream().mapToInt(Integer::intValue).sum();
              if (sumByAge != children) {
                issues.add(
                    history.label(),
                    "%s: suma dzieci według wieku (%d) różni się od liczby dzieci (%d)"
                        .formatted(schoolYear, sumByAge, children));
              }
            });
  }

  private static boolean sameBuilding(Address first, Address second) {
    return Objects.equals(first.street(), second.street())
        && Objects.equals(first.building(), second.building());
  }

  private static String describe(Address address) {
    return address.street() + " " + address.building();
  }
}
