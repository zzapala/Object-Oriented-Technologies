package pl.edu.agh.to.familydistricts.importer;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Import tabel z portalu Otwarte Dane UM Krakowa. Liczbę pobranych wierszy porównuje z {@code
 * number_of_rows} z metadanych API.
 */
@Component
public class PortalImporter {

  static final String API_BASE = "https://api.um.krakow.pl/";
  static final String PAGE_BASE = "https://otwartedane.um.krakow.pl/zbiory-danych/";
  static final int MAX_ROWS = 100_000;

  private final HttpFetcher fetcher;
  private final JsonMapper mapper;
  private final Clock clock;

  public PortalImporter(HttpFetcher fetcher, JsonMapper mapper, Clock clock) {
    this.fetcher = fetcher;
    this.mapper = mapper;
    this.clock = clock;
  }

  public DatasetSnapshot fetch(Dataset dataset, PortalTable table) {
    URI dataUri =
        URI.create(API_BASE + table.api() + "/v1/" + table.table() + "?$first=" + MAX_ROWS);
    int declaredRows = declaredRows(table);
    JsonNode rows = mapper.readTree(fetcher.fetchText(dataUri)).path("value");
    if (!rows.isArray()) {
      throw new DataImportException(dataset + ": odpowiedź nie zawiera tablicy 'value'");
    }
    if (rows.size() != declaredRows) {
      throw new DataImportException(
          "%s: pobrano %d wierszy, portal deklaruje %d"
              .formatted(dataset, rows.size(), declaredRows));
    }
    return new DatasetSnapshot(
        dataset,
        dataUri.toString(),
        stateDate(table),
        null,
        clock.instant(),
        declaredRows,
        "metadata.number_of_rows = " + declaredRows,
        rows);
  }

  private int declaredRows(PortalTable table) {
    URI metadataUri = URI.create(API_BASE + table.api() + "/v1/metadata");
    String expectedName = table.table().replace('-', '_');
    for (JsonNode object : mapper.readTree(fetcher.fetchText(metadataUri)).path("value")) {
      if (object.path("object_name").asString().equalsIgnoreCase(expectedName)) {
        return object.path("number_of_rows").asInt();
      }
    }
    throw new DataImportException("Brak tabeli " + table.table() + " w " + metadataUri);
  }

  private LocalDate stateDate(PortalTable table) {
    URI pageUri = URI.create(PAGE_BASE + table.pageSlug());
    return StateDateParser.fromTableName(table.table())
        .or(() -> StateDateParser.fromDescription(fetcher.fetchText(pageUri)))
        .orElseThrow(() -> new DataImportException("Brak daty stanu w opisie zbioru " + pageUri));
  }
}
