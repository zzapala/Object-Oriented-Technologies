package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Buduje surowe zbiory SIO do testów przetwarzania przedszkoli. */
final class SioRows {

  static final JsonMapper MAPPER = JsonMapper.builder().build();

  private SioRows() {}

  /** Wiersz SIO z typowymi wartościami; {@code overrides} zastępuje lub usuwa (null) kolumny. */
  static ObjectNode row(String rspo, Map<String, Object> overrides) {
    ObjectNode row = MAPPER.createObjectNode();
    row.put("RSPO", rspo);
    row.put("NazwaPlacowki", "PRZEDSZKOLE " + rspo);
    row.put("Ulica", "ul. Grażyny");
    row.put("nrDomu", "18");
    row.putNull("nrLokalu");
    row.put("kodPocztowy", "31-217");
    row.put("Miejscowosc", "Kraków-Krowodrza");
    row.put("TypPodmiotu", "Przedszkole");
    row.put("SpecyfikaSzkoly", "brak specyfiki");
    row.put("Publicznosc", "publiczna");
    row.put("lb_miejsc", 25);
    row.put("lb_oddzialow", 1);
    row.put("lb_ucz_ogolem", 3);
    row.put("2 lata ogółem", 1);
    row.put("3 lata ogółem", 2);
    row.putNull("4 lata ogółem");
    overrides.forEach((column, value) -> row.set(column, MAPPER.valueToTree(value)));
    return row;
  }

  static ObjectNode row(String rspo) {
    return row(rspo, Map.of());
  }

  static DatasetSnapshot year2024(ObjectNode... rows) {
    return snapshot(Dataset.PRZEDSZKOLA_2024_25, "2024/25", LocalDate.of(2024, 9, 30), rows);
  }

  static DatasetSnapshot year2025(ObjectNode... rows) {
    return snapshot(Dataset.PRZEDSZKOLA_2025_26, "2025/26", LocalDate.of(2025, 9, 30), rows);
  }

  private static DatasetSnapshot snapshot(
      Dataset dataset, String schoolYear, LocalDate stateDate, ObjectNode... rows) {
    ArrayNode data = MAPPER.createArrayNode();
    List.of(rows).forEach(data::add);
    return new DatasetSnapshot(
        dataset,
        "https://example.org/" + dataset,
        stateDate,
        schoolYear,
        Instant.parse("2026-12-01T10:00:00Z"),
        null,
        "test",
        data);
  }
}
