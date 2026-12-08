package pl.edu.agh.to.familydistricts.importer;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;

@Component
public class SioImporter {

  static final String API_BASE = "https://api.dane.gov.pl/1.4/resources/";

  private final HttpFetcher fetcher;
  private final JsonMapper mapper;
  private final Clock clock;

  public SioImporter(HttpFetcher fetcher, JsonMapper mapper, Clock clock) {
    this.fetcher = fetcher;
    this.mapper = mapper;
    this.clock = clock;
  }

  public DatasetSnapshot fetch(Dataset dataset, SioWorkbook workbook) {
    URI resourceUri = URI.create(API_BASE + workbook.resourceId());
    JsonNode attributes =
        mapper.readTree(fetcher.fetchText(resourceUri)).path("data").path("attributes");
    String fileUrl = attributes.path("link").asString();
    if (fileUrl.isBlank()) {
      throw new DataImportException(dataset + ": brak adresu pliku w " + resourceUri);
    }
    LocalDate stateDate =
        StateDateParser.fromDescription(attributes.path("description").asString())
            .orElseThrow(() -> new DataImportException(dataset + ": brak daty stanu w opisie"));
    String schoolYear =
        StateDateParser.schoolYear(attributes.path("title").asString())
            .orElseThrow(() -> new DataImportException(dataset + ": brak roku szkolnego w tytule"));

    byte[] file = fetcher.fetchBytes(URI.create(fileUrl));
    long expectedSize = attributes.path("file_size").asLong();
    if (file.length != expectedSize) {
      throw new DataImportException(
          "%s: pobrano %d B, portal deklaruje %d B".formatted(dataset, file.length, expectedSize));
    }
    ArrayNode rows = SioWorkbookReader.readKrakowRows(file);
    return new DatasetSnapshot(
        dataset,
        fileUrl,
        stateDate,
        schoolYear,
        clock.instant(),
        null,
        "file_size = %d B, nagłówek zgodny, każdy wiersz ma RSPO".formatted(expectedSize),
        rows);
  }
}
