package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Buduje tabele żłobków i klubów z portalu UMK do testów. */
final class PortalRows {

  static final JsonMapper MAPPER = JsonMapper.builder().build();

  private PortalRows() {}

  /**
   * Wiersz w układzie portalu, z nazwami kolumn ze spacją na końcu jak w danych źródłowych; {@code
   * overrides} zastępuje kolumny.
   */
  static ObjectNode row(String name, Map<String, Object> overrides) {
    ObjectNode row = MAPPER.createObjectNode();
    row.put("Lp", 1.0);
    row.put("Nazwa", name);
    row.put("Ulica", "Wiedeńska");
    row.put("Numer budynku", "108");
    row.putNull("Numer lokalu ");
    row.put("Kod pocztowy ", "30-147");
    row.put("Miasto", "Kraków");
    row.put("Telefon", 602454775.0);
    row.put("Liczba miejsc ", 15.0);
    overrides.forEach((column, value) -> row.set(column, MAPPER.valueToTree(value)));
    return row;
  }

  static ObjectNode row(String name) {
    return row(name, Map.of());
  }

  static DatasetSnapshot table(Dataset dataset, ObjectNode... rows) {
    ArrayNode data = MAPPER.createArrayNode();
    List.of(rows).forEach(data::add);
    return new DatasetSnapshot(
        dataset,
        "https://example.org/" + dataset,
        LocalDate.of(2026, 7, 22),
        null,
        Instant.parse("2026-12-01T10:00:00Z"),
        rows.length,
        "test",
        data);
  }
}
