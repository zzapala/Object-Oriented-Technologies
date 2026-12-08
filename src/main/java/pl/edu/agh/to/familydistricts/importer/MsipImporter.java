package pl.edu.agh.to.familydistricts.importer;

import java.net.URI;
import java.time.Clock;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Import warstwy ArcGIS z MSIP. Gdy serwer ustawi {@code exceededTransferLimit}, pobiera kolejne
 * strony przez {@code resultOffset}. Liczbę obiektów porównuje z {@code returnCountOnly}.
 */
@Component
public class MsipImporter {

  static final String SPATIAL_REFERENCE = "2180";

  private final HttpFetcher fetcher;
  private final JsonMapper mapper;
  private final Clock clock;

  public MsipImporter(HttpFetcher fetcher, JsonMapper mapper, Clock clock) {
    this.fetcher = fetcher;
    this.mapper = mapper;
    this.clock = clock;
  }

  public DatasetSnapshot fetch(Dataset dataset, MsipLayer layer) {
    int declaredCount = readJson(countUri(layer)).path("count").asInt(-1);
    ArrayNode features = JsonNodeFactory.instance.arrayNode();
    int pages = 0;
    boolean hasMore = true;
    while (hasMore) {
      JsonNode page = readJson(pageUri(layer, features.size()));
      JsonNode pageFeatures = page.path("features");
      pageFeatures.forEach(features::add);
      pages++;
      hasMore = page.path("exceededTransferLimit").asBoolean(false) && !pageFeatures.isEmpty();
    }
    if (features.size() != declaredCount) {
      throw new DataImportException(
          "%s: pobrano %d obiektów, serwer deklaruje %d"
              .formatted(dataset, features.size(), declaredCount));
    }
    return new DatasetSnapshot(
        dataset,
        pageUri(layer, 0).toString(),
        null,
        null,
        clock.instant(),
        declaredCount,
        "returnCountOnly = %d, stron: %d, exceededTransferLimit obsłużony"
            .formatted(declaredCount, pages),
        features);
  }

  private JsonNode readJson(URI uri) {
    JsonNode json = mapper.readTree(fetcher.fetchText(uri));
    if (json.has("error")) {
      throw new DataImportException("Błąd serwera MSIP dla " + uri + ": " + json.get("error"));
    }
    return json;
  }

  static URI countUri(MsipLayer layer) {
    return URI.create(layer.layerUrl() + "/query?where=1%3D1&returnCountOnly=true&f=json");
  }

  static URI pageUri(MsipLayer layer, int offset) {
    String orderBy = layer.outFields().split(",")[0];
    return URI.create(
        layer.layerUrl()
            + "/query?where=1%3D1&outFields="
            + layer.outFields()
            + "&outSR="
            + SPATIAL_REFERENCE
            + "&orderByFields="
            + orderBy
            + "&resultOffset="
            + offset
            + "&f=json");
  }
}
