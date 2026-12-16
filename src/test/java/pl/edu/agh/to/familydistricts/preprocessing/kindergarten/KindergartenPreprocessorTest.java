package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.edu.agh.to.familydistricts.preprocessing.kindergarten.SioRows.row;
import static pl.edu.agh.to.familydistricts.preprocessing.kindergarten.SioRows.year2024;
import static pl.edu.agh.to.familydistricts.preprocessing.kindergarten.SioRows.year2025;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;
import pl.edu.agh.to.familydistricts.domain.Publicness;
import pl.edu.agh.to.familydistricts.domain.Rspo;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.Issue;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;

class KindergartenPreprocessorTest {

  private final KindergartenPreprocessor preprocessor = new KindergartenPreprocessor();

  @Test
  void readsBothSioSchoolYearsIntoKindergartenFile() {
    assertThat(preprocessor.output()).isEqualTo(ProcessedFile.PRZEDSZKOLA);
    assertThat(preprocessor.inputs())
        .containsExactly(Dataset.PRZEDSZKOLA_2024_25, Dataset.PRZEDSZKOLA_2025_26);
  }

  @Test
  void mapsSioRowToKindergarten() {
    ProcessedDataset<Kindergarten> result = preprocessor.process(List.of(year2024(row("278507"))));

    assertThat(result.records())
        .containsExactly(
            new Kindergarten(
                Rspo.of("278507"),
                "PRZEDSZKOLE 278507",
                KindergartenType.KINDERGARTEN,
                Publicness.PUBLIC,
                false,
                new Address("Grażyny", "18", "31-217", "Kraków"),
                Map.of("2024/25", new KindergartenYear(25, 1, 3, Map.of(2, 1, 3, 2, 4, 0)))));
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void mergesSchoolYearsByRspoAndTakesNameFromLatestYear() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(
            List.of(
                year2025(row("481807", Map.of("NazwaPlacowki", "PRZEDSZKOLE NR 50 IM. PATRONA"))),
                year2024(row("481807", Map.of("NazwaPlacowki", "PRZEDSZKOLE NR 50")))));

    Kindergarten kindergarten = result.records().getFirst();
    assertThat(kindergarten.name()).isEqualTo("PRZEDSZKOLE NR 50 IM. PATRONA");
    assertThat(kindergarten.years()).containsOnlyKeys("2024/25", "2025/26");
    assertThat(result.sources())
        .extracting(SourceInfo::dataset)
        .containsExactly(Dataset.PRZEDSZKOLA_2024_25, Dataset.PRZEDSZKOLA_2025_26);
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void reportsKindergartenMissingInOneYear() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(List.of(year2024(row("1"), row("2")), year2025(row("2"))));

    assertThat(result.records()).hasSize(2);
    assertThat(result.issues())
        .containsExactly(new Issue("RSPO 1", "brak w roku szkolnym 2025/26"));
  }

  @Test
  void reportsAddressChangeAndUsesLatestAddress() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(
            List.of(
                year2024(
                    row(
                        "6577",
                        Map.of("Ulica", "ul. Marii i Bolesława Wysłouchów", "nrDomu", "4"))),
                year2025(row("6577", Map.of("Ulica", "ul. Fabryczna", "nrDomu", "11")))));

    assertThat(result.records().getFirst().address().street()).isEqualTo("Fabryczna");
    assertThat(result.issues())
        .containsExactly(
            new Issue(
                "RSPO 6577",
                "zmiana adresu w roku szkolnym 2025/26: Marii i Bolesława Wysłouchów 4 → Fabryczna 11"));
  }

  @Test
  void changeOfUnitOrPostalCodeIsNotAnAddressChange() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(
            List.of(
                year2024(row("1")),
                year2025(row("1", Map.of("nrLokalu", "LU2", "kodPocztowy", "31-218")))));

    assertThat(result.issues()).isEmpty();
  }

  @Test
  void reportsMoreChildrenThanPlacesAndKeepsRecord() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(List.of(year2024(row("5025", Map.of("lb_miejsc", 2)))));

    assertThat(result.records()).hasSize(1);
    assertThat(result.issues())
        .containsExactly(new Issue("RSPO 5025", "2024/25: więcej dzieci (3) niż miejsc (2)"));
  }

  @Test
  void reportsChildrenByAgeNotAddingUpToTotal() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(List.of(year2024(row("1", Map.of("lb_ucz_ogolem", 4)))));

    assertThat(result.issues())
        .containsExactly(
            new Issue(
                "RSPO 1", "2024/25: suma dzieci według wieku (3) różni się od liczby dzieci (4)"));
  }

  @Test
  void mapsTypePublicityAndSpecifics() {
    Kindergarten kindergarten =
        preprocessor
            .process(
                List.of(
                    year2024(
                        row(
                            "1",
                            Map.of(
                                "TypPodmiotu", "Punkt przedszkolny",
                                "Publicznosc", "niepubliczna",
                                "SpecyfikaSzkoly", "specjalna")))))
            .records()
            .getFirst();

    assertThat(kindergarten.type()).isEqualTo(KindergartenType.PRESCHOOL_POINT);
    assertThat(kindergarten.publicness()).isEqualTo(Publicness.NON_PUBLIC);
    assertThat(kindergarten.special()).isTrue();
  }

  @Test
  void skipsUnreadableRowsWithIssue() {
    Map<String, Object> noPlaces = new HashMap<>();
    noPlaces.put("lb_miejsc", null);
    Map<String, Object> noRspo = new HashMap<>();
    noRspo.put("RSPO", null);

    ProcessedDataset<Kindergarten> result =
        preprocessor.process(
            List.of(
                year2024(
                    row("1", Map.of("Publicznosc", "prywatna")),
                    row("2", noPlaces),
                    row("3", noRspo),
                    row("4"))));

    assertThat(result.records()).extracting(Kindergarten::rspo).containsExactly(Rspo.of("4"));
    assertThat(result.issues())
        .extracting(Issue::record)
        .containsExactly("RSPO 1", "RSPO 2", "2024/25, wiersz 3");
    assertThat(result.issues().getFirst().description()).contains("prywatna");
  }

  @Test
  void reportsDuplicatedRspoWithinYearAndKeepsFirstRow() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(
            List.of(year2024(row("1"), row("1", Map.of("NazwaPlacowki", "DUPLIKAT")))));

    assertThat(result.records()).extracting(Kindergarten::name).containsExactly("PRZEDSZKOLE 1");
    assertThat(result.issues())
        .containsExactly(
            new Issue("RSPO 1", "2024/25: powtórzony numer RSPO, pominięto kolejny wiersz"));
  }

  @Test
  void sortsRecordsByRspoNumerically() {
    ProcessedDataset<Kindergarten> result =
        preprocessor.process(List.of(year2024(row("1000"), row("999"), row("20"))));

    assertThat(result.records())
        .extracting(Kindergarten::rspo)
        .containsExactly(Rspo.of("20"), Rspo.of("999"), Rspo.of("1000"));
  }

  @Test
  void rejectsSnapshotWithoutSchoolYear() {
    DatasetSnapshot withoutYear =
        new DatasetSnapshot(
            Dataset.PARKI,
            "https://example.org",
            null,
            null,
            Instant.parse("2026-12-01T10:00:00Z"),
            null,
            "test",
            SioRows.MAPPER.createArrayNode());

    assertThatThrownBy(() -> preprocessor.process(List.of(withoutYear, year2024())))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("PARKI");
  }
}
