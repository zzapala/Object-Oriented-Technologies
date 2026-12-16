package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;
import pl.edu.agh.to.familydistricts.domain.Publicness;
import pl.edu.agh.to.familydistricts.domain.Rspo;
import pl.edu.agh.to.familydistricts.preprocessing.Issue;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;

class KindergartenChecksTest {

  private static final List<String> BOTH_YEARS = List.of("2024/25", "2025/26");

  @Test
  void missingSchoolYearListsAbsentYears() {
    assertThat(
            run(
                KindergartenChecks::missingSchoolYear,
                history(Map.of("2025/26", entry("Lea", "1", 10, 5)))))
        .containsExactly(new Issue("RSPO 7", "brak w roku szkolnym 2024/25"));
    assertThat(run(KindergartenChecks::missingSchoolYear, bothYears(entry("Lea", "1", 10, 5))))
        .isEmpty();
  }

  @Test
  void addressChangeComparesStreetAndBuildingOnly() {
    KindergartenHistory moved =
        history(Map.of("2024/25", entry("Lea", "1", 10, 5), "2025/26", entry("Lea", "1A", 10, 5)));

    assertThat(run(KindergartenChecks::addressChange, moved))
        .containsExactly(
            new Issue("RSPO 7", "zmiana adresu w roku szkolnym 2025/26: Lea 1 → Lea 1A"));
    assertThat(run(KindergartenChecks::addressChange, bothYears(entry("Lea", "1", 10, 5))))
        .isEmpty();
  }

  @Test
  void overCapacityReportsEachYear() {
    KindergartenHistory history =
        history(Map.of("2024/25", entry("Lea", "1", 10, 11), "2025/26", entry("Lea", "1", 10, 10)));

    assertThat(run(KindergartenChecks::overCapacity, history))
        .containsExactly(new Issue("RSPO 7", "2024/25: więcej dzieci (11) niż miejsc (10)"));
  }

  @Test
  void childrenByAgeSumMustMatchTotal() {
    KindergartenEntry mismatched =
        new KindergartenEntry(
            Rspo.of("7"),
            "P",
            KindergartenType.KINDERGARTEN,
            Publicness.PUBLIC,
            false,
            address("Lea", "1"),
            new KindergartenYear(10, 1, 5, Map.of(3, 2, 4, 2)));

    assertThat(run(KindergartenChecks::childrenByAgeSum, history(Map.of("2024/25", mismatched))))
        .containsExactly(
            new Issue(
                "RSPO 7", "2024/25: suma dzieci według wieku (4) różni się od liczby dzieci (5)"));
    assertThat(run(KindergartenChecks::childrenByAgeSum, bothYears(entry("Lea", "1", 10, 5))))
        .isEmpty();
  }

  @Test
  void runsAllChecksInOrder() {
    assertThat(KindergartenChecks.ALL).hasSize(4);
  }

  @Test
  void historyExposesLatestYear() {
    KindergartenEntry latest = entry("Fabryczna", "11", 10, 5);
    KindergartenHistory history =
        history(Map.of("2025/26", latest, "2024/25", entry("Lea", "1", 10, 5)));

    assertThat(history.latest()).isEqualTo(latest);
    assertThat(history.label()).isEqualTo("RSPO 7");
  }

  private static List<Issue> run(KindergartenCheck check, KindergartenHistory history) {
    Issues issues = new Issues();
    check.check(history, issues);
    return issues.sortedBy(String::compareTo);
  }

  private static KindergartenHistory bothYears(KindergartenEntry entry) {
    return history(Map.of("2024/25", entry, "2025/26", entry));
  }

  private static KindergartenHistory history(Map<String, KindergartenEntry> years) {
    return new KindergartenHistory(Rspo.of("7"), new TreeMap<>(years), BOTH_YEARS);
  }

  private static KindergartenEntry entry(String street, String building, int places, int children) {
    return new KindergartenEntry(
        Rspo.of("7"),
        "P",
        KindergartenType.KINDERGARTEN,
        Publicness.PUBLIC,
        false,
        address(street, building),
        new KindergartenYear(places, 1, children, Map.of(3, children)));
  }

  private static Address address(String street, String building) {
    return new Address(street, building, "31-217", "Kraków");
  }
}
