package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.edu.agh.to.familydistricts.preprocessing.childcare.PortalRows.row;
import static pl.edu.agh.to.familydistricts.preprocessing.childcare.PortalRows.table;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.preprocessing.Issue;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.PolishCollation;

class PortalFacilityReaderTest {

  private final Issues issues = new Issues();

  @Test
  void readsNameAddressAndPlacesIgnoringSpacesInColumnNames() {
    List<PortalFacility> facilities =
        PortalFacilityReader.read(
            table(
                Dataset.KLUBY_DZIECIECE,
                row(
                    " Klub  Malucha ",
                    Map.of("Ulica", "Aleja 29 Listopada ", "Numer lokalu ", "LU"))),
            issues);

    assertThat(facilities)
        .containsExactly(
            new PortalFacility(
                "Klub Malucha",
                new Address("Aleja 29 Listopada", "108", Optional.of("LU"), "30-147", "Kraków"),
                15));
    assertThat(issues()).isEmpty();
  }

  @Test
  void keepsFacilityWithPostalCodeOutsideKrakowAndReportsIt() {
    List<PortalFacility> facilities =
        PortalFacilityReader.read(
            table(
                Dataset.KLUBY_DZIECIECE,
                row(
                    "Klub",
                    Map.of(
                        "Ulica",
                        "Tadeusza Romanowicza",
                        "Numer budynku",
                        "5",
                        "Kod pocztowy ",
                        "33-332"))),
            issues);

    assertThat(facilities).hasSize(1);
    assertThat(issues())
        .containsExactly(
            new Issue(
                "Klub (Tadeusza Romanowicza 5)",
                "kod pocztowy spoza Krakowa: 33-332; zostawiony bez zmian"));
  }

  @Test
  void skipsUnreadableRowsWithIssue() {
    Map<String, Object> noName = new HashMap<>();
    noName.put("Nazwa", null);

    List<PortalFacility> facilities =
        PortalFacilityReader.read(
            table(
                Dataset.ZLOBKI_PRYWATNE,
                row("Bez miejsc", Map.of("Liczba miejsc ", "dużo")),
                row("x", noName),
                row("Dobry")),
            issues);

    assertThat(facilities).extracting(PortalFacility::name).containsExactly("Dobry");
    assertThat(issues())
        .extracting(Issue::record)
        .containsExactly("Bez miejsc (zlobki-prywatne, wiersz 1)", "zlobki-prywatne, wiersz 2");
  }

  @Test
  void skipsRepeatedIdenticalRowsWithIssueButKeepsOtherUnits() {
    List<PortalFacility> facilities =
        PortalFacilityReader.read(
            table(
                Dataset.ZLOBKI_PRYWATNE,
                row("Hutniczek"),
                row("Hutniczek", Map.of("Numer lokalu ", "U1")),
                row("Hutniczek"),
                row("Hutniczek")),
            issues);

    assertThat(facilities)
        .extracting(facility -> facility.address().unit().orElse(null))
        .containsExactly(null, "U1");
    assertThat(issues())
        .containsExactly(
            new Issue(
                "Hutniczek (Wiedeńska 108)",
                "powtórzony wiersz z identycznymi danymi; pominięto go"),
            new Issue(
                "Hutniczek (Wiedeńska 108)",
                "powtórzony wiersz z identycznymi danymi; pominięto go"));
  }

  @Test
  void labelIncludesUnitWhenPresent() {
    PortalFacility facility =
        new PortalFacility(
            "Klub", new Address("Grażyny", "18", Optional.of("U1"), "31-217", "Kraków"), 10);

    assertThat(facility.label()).isEqualTo("Klub (Grażyny 18/U1)");
  }

  private List<Issue> issues() {
    return issues.sortedBy(PolishCollation.ORDER);
  }
}
