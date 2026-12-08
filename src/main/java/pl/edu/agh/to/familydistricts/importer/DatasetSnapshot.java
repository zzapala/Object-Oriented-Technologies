package pl.edu.agh.to.familydistricts.importer;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import tools.jackson.databind.JsonNode;

/**
 * @param dataset który zbiór
 * @param sourceUrl adres, z którego pobrano dane
 * @param stateDate data stanu danych z opisu zbioru; {@code null}, jeśli źródło jej nie podaje
 * @param schoolYear rok szkolny, np. {@code 2024/25}; {@code null} dla zbiorów spoza SIO
 * @param fetchedAt chwila pobrania
 * @param declaredRows liczba wierszy zadeklarowana przez źródło; {@code null}, jeśli źródło jej nie
 *     podaje
 * @param completenessCheck opis wykonanego sprawdzenia kompletności
 * @param data surowe dane: tablica rekordów
 */
public record DatasetSnapshot(
    Dataset dataset,
    String sourceUrl,
    LocalDate stateDate,
    String schoolYear,
    Instant fetchedAt,
    Integer declaredRows,
    String completenessCheck,
    JsonNode data) {

  private static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");

  public int rowCount() {
    return data.size();
  }

  public String versionLabel() {
    if (schoolYear != null) {
      return "rok-" + schoolYear.replace('/', '-');
    }
    if (stateDate != null) {
      return "stan-" + stateDate;
    }
    return "pobrano-" + LocalDate.ofInstant(fetchedAt, WARSAW);
  }
}
