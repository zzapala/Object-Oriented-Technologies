package pl.edu.agh.to.familydistricts.preprocessing.parks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.Park;
import pl.edu.agh.to.familydistricts.domain.ParkKind;
import pl.edu.agh.to.familydistricts.domain.ParkType;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.Issue;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

class ParkPreprocessorTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  private final ParkPreprocessor preprocessor = new ParkPreprocessor();

  @Test
  void readsCityParksTable() {
    assertThat(preprocessor.output()).isEqualTo(ProcessedFile.PARKI);
    assertThat(preprocessor.inputs()).containsExactly(Dataset.PARKI, Dataset.PARKI_KIESZONKOWE);
  }

  @Test
  void mapsParksWithDistrictListsSortedByPolishName() {
    ProcessedDataset<Park> result =
        preprocessor.process(
            List.of(
                parks(
                    row("Park Złocień", "Park", "XII Bieżanów - Prokocim", 0.69),
                    row("Bulwary Wisły", "Park", "I, II, VII, VIII, XIII", 42.05),
                    row(
                        "Park Łagiewnicki",
                        "park rzeczny",
                        "IX Łagiewniki - Borek Fałęcki",
                        2.95))));

    assertThat(result.records())
        .containsExactly(
            new Park(
                "Bulwary Wisły",
                ParkKind.CITY_PARK,
                ParkType.PARK,
                List.of(District.I, District.II, District.VII, District.VIII, District.XIII),
                42.05),
            new Park(
                "Park Łagiewnicki",
                ParkKind.CITY_PARK,
                ParkType.RIVER_PARK,
                List.of(District.IX),
                2.95),
            new Park(
                "Park Złocień", ParkKind.CITY_PARK, ParkType.PARK, List.of(District.XII), 0.69));
    assertThat(result.records().stream().mapToDouble(Park::areaHa).sum()).isEqualTo(45.69);
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void readsPocketParksWithTheirOwnColumnNames() {
    Map<String, Object> square = new HashMap<>();
    square.put("Lp", 1);
    square.put("TYP", "Skwer");
    square.put("NAZWA", "Artystyczny Ogród Krakowian");
    square.put("DZIELNICA", "VII Zwierzyniec");
    square.put("NR DZIELNICY", "VII ");
    square.put("POW_HA", 0.0977);

    ProcessedDataset<Park> result =
        preprocessor.process(
            List.of(
                parks(row("Planty", "Park", "I Stare Miasto", 20.41)),
                table(Dataset.PARKI_KIESZONKOWE, MAPPER.valueToTree(square))));

    assertThat(result.records())
        .containsExactly(
            new Park(
                "Artystyczny Ogród Krakowian",
                ParkKind.POCKET_PARK,
                ParkType.SQUARE,
                List.of(District.VII),
                0.0977),
            new Park("Planty", ParkKind.CITY_PARK, ParkType.PARK, List.of(District.I), 20.41));
    assertThat(result.sources()).hasSize(2);
  }

  @Test
  void rejectsTableThatIsNotAParkTable() {
    List<DatasetSnapshot> clubs = List.of(table(Dataset.KLUBY_DZIECIECE));

    assertThatThrownBy(() -> preprocessor.process(clubs))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("KLUBY_DZIECIECE");
  }

  @Test
  void takesNumberWhenDistrictNameDoesNotMatch() {
    ProcessedDataset<Park> result =
        preprocessor.process(List.of(parks(row("Park Złocień", "Park", "XII Bieżanów", 0.69))));

    assertThat(result.records().getFirst().districts()).containsExactly(District.XII);
    assertThat(result.issues())
        .containsExactly(
            new Issue(
                "Park Złocień",
                "nazwa „XII Bieżanów” nie pasuje do dzielnicy XII (Bieżanów-Prokocim); przyjęto numer"));
  }

  @Test
  void skipsUnreadableRowsWithIssue() {
    ObjectNode noName = row("x", "Park", "I", 1.0);
    noName.putNull("Nazwa");

    ProcessedDataset<Park> result =
        preprocessor.process(
            List.of(
                parks(
                    row("Las Wolski", "Las", "VII", 1.0),
                    row("Park bez dzielnicy", "Park", "Kraków", 1.0),
                    row("Park XIX", "Park", "XIX", 1.0),
                    row("Park bez powierzchni", "Park", "I", null),
                    noName,
                    row("Planty", "Park", "I Stare Miasto", 20.41))));

    assertThat(result.records()).extracting(Park::name).containsExactly("Planty");
    assertThat(result.issues())
        .extracting(Issue::record)
        .containsExactlyInAnyOrder(
            "Las Wolski",
            "Park bez dzielnicy",
            "Park bez powierzchni",
            "Park XIX",
            "parki, wiersz 5");
  }

  @Test
  void parsesDistrictListWithoutNames() {
    List<String> notes = new ArrayList<>();

    assertThat(ParkPreprocessor.districts(" XV , xvi", notes))
        .containsExactly(District.XV, District.XVI);
    assertThat(notes).isEmpty();
  }

  @Test
  void skippedParkLeavesNoNoteAboutDistrictName() {
    ProcessedDataset<Park> result =
        preprocessor.process(List.of(parks(row("Park", "Park", "XII Bieżanów, XIX", 1.0))));

    assertThat(result.records()).isEmpty();
    assertThat(result.issues())
        .singleElement()
        .extracting(Issue::description)
        .asString()
        .startsWith("pominięto wiersz");
  }

  private static ObjectNode row(String name, String type, String districts, Double area) {
    Map<String, Object> values = new HashMap<>();
    values.put("Lp", 1.0);
    values.put("Typ", type);
    values.put("Nazwa", name);
    values.put("Dzielnica", districts);
    values.put("Powierzchnia_ha", area);
    return MAPPER.valueToTree(values);
  }

  private static DatasetSnapshot parks(ObjectNode... rows) {
    return table(Dataset.PARKI, rows);
  }

  private static DatasetSnapshot table(Dataset dataset, ObjectNode... rows) {
    ArrayNode data = MAPPER.createArrayNode();
    List.of(rows).forEach(data::add);
    return new DatasetSnapshot(
        dataset,
        "https://example.org/" + dataset,
        LocalDate.of(2026, 10, 26),
        null,
        Instant.parse("2026-12-01T10:00:00Z"),
        rows.length,
        "test",
        data);
  }
}
