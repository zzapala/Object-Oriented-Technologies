package pl.edu.agh.to.familydistricts.preprocessing.residents;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.Issue;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

class ResidentsPreprocessorTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();
  private static final LocalDate END_OF_2025 = LocalDate.of(2025, 12, 31);

  private final ResidentsPreprocessor preprocessor = new ResidentsPreprocessor();

  @Test
  void readsThreeYearsOfResidents() {
    assertThat(preprocessor.output()).isEqualTo(ProcessedFile.MIESZKANCY);
    assertThat(preprocessor.inputs())
        .containsExactly(Dataset.MIESZKANCY_2023, Dataset.MIESZKANCY_2024, Dataset.MIESZKANCY_2025);
  }

  @Test
  void sumsBothSexesByAgeAndFillsMissingAgesWithZero() {
    ProcessedDataset<DistrictPopulation> result =
        preprocessor.process(
            List.of(
                snapshot2025(
                    allDistricts(
                        row(1, "Dzielnica I Stare Miasto", "M", 2025, 2),
                        row(1, "Dzielnica I Stare Miasto", "K", 2025, 3),
                        row(1, "Dzielnica I Stare Miasto", "K", 2022, 4)))));

    DistrictPopulation oldTown = result.records().getFirst();
    assertThat(oldTown.district()).isEqualTo(District.I);
    assertThat(oldTown.stateDate()).isEqualTo(END_OF_2025);
    assertThat(oldTown.byAge())
        .hasSize(26)
        .containsEntry(0, 5)
        .containsEntry(1, 0)
        .containsEntry(2, 0)
        .containsEntry(3, 4)
        .containsEntry(24, 0)
        .containsEntry(25, 1);
    assertThat(oldTown.total()).isEqualTo(10);
    assertThat(result.records()).hasSize(18);
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void ordersRecordsByStateDateThenDistrict() {
    ProcessedDataset<DistrictPopulation> result =
        preprocessor.process(
            List.of(
                snapshot2025(allDistricts()),
                snapshot(Dataset.MIESZKANCY_2023, LocalDate.of(2023, 12, 31), allDistricts())));

    assertThat(result.records().getFirst().stateDate()).isEqualTo(LocalDate.of(2023, 12, 31));
    assertThat(result.records().get(18).stateDate()).isEqualTo(END_OF_2025);
    assertThat(result.records().get(1).district()).isEqualTo(District.II);
  }

  @Test
  void reportsMissingDistrictAndSkipsInvalidRows() {
    ArrayNode rows = allDistricts();
    rows.remove(17);
    rows.add(row(19, "Dzielnica XIX", "K", 2000, 1));
    rows.add(row(1, "Dzielnica I Stare Miasto", "K", 2026, 1));
    rows.add(row(1, "Dzielnica I Stare Miasto", "K", 2000, -1));

    ProcessedDataset<DistrictPopulation> result = preprocessor.process(List.of(snapshot2025(rows)));

    assertThat(result.records()).hasSize(17);
    assertThat(result.issues())
        .extracting(Issue::description)
        .containsExactlyInAnyOrder(
            "brak mieszkańców tej dzielnicy w zbiorze",
            "pominięto wiersz, którego nie da się odczytać: nie ma dzielnicy o numerze 19",
            "pominięto wiersz, którego nie da się odczytać: rok urodzenia późniejszy niż data stanu",
            "pominięto wiersz, którego nie da się odczytać: ujemna liczba osób: -1");
  }

  @Test
  void reportsDistrictNameNotMatchingNumberOnce() {
    ArrayNode rows = allDistricts();
    rows.add(row(2, "Dzielnica III Prądnik Czerwony", "K", 2000, 1));
    rows.add(row(2, "Dzielnica III Prądnik Czerwony", "M", 2000, 1));

    ProcessedDataset<DistrictPopulation> result = preprocessor.process(List.of(snapshot2025(rows)));

    assertThat(result.issues())
        .containsExactly(
            new Issue(
                "mieszkancy-2025, dzielnica II",
                "nazwa „Dzielnica III Prądnik Czerwony” nie pasuje do numeru dzielnicy (Grzegórzki);"
                    + " przyjęto numer"));
    assertThat(result.records().get(1).total()).isEqualTo(3);
  }

  @Test
  void rejectsSnapshotWithoutStateDate() {
    DatasetSnapshot withoutDate = snapshot(Dataset.MIESZKANCY_2025, null, allDistricts());

    assertThatThrownBy(() -> preprocessor.process(List.of(withoutDate)))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("MIESZKANCY_2025");
  }

  /** Po jednym mieszkańcu urodzonym w 2000 r. w każdej dzielnicy, plus podane wiersze. */
  private static ArrayNode allDistricts(ObjectNode... extra) {
    ArrayNode rows = MAPPER.createArrayNode();
    for (District district : District.values()) {
      rows.add(
          row(
              district.number(),
              "Dzielnica " + district + " " + district.districtName(),
              "K",
              2000,
              1));
    }
    List.of(extra).forEach(rows::add);
    return rows;
  }

  private static ObjectNode row(int district, String label, String sex, int birthYear, int count) {
    ObjectNode row = MAPPER.createObjectNode();
    row.put("Lp", 1);
    row.put("Nr_Dzielnicy", (double) district);
    row.put("Dzielnica", label);
    row.put("Płeć", sex);
    row.put("Rok_Urodzenia", birthYear);
    row.put("Liczba_osób", count);
    return row;
  }

  private static DatasetSnapshot snapshot2025(ArrayNode rows) {
    return snapshot(Dataset.MIESZKANCY_2025, END_OF_2025, rows);
  }

  private static DatasetSnapshot snapshot(Dataset dataset, LocalDate stateDate, ArrayNode rows) {
    return new DatasetSnapshot(
        dataset,
        "https://example.org/" + dataset,
        stateDate,
        null,
        Instant.parse("2026-12-01T10:00:00Z"),
        rows.size(),
        "test",
        rows);
  }
}
