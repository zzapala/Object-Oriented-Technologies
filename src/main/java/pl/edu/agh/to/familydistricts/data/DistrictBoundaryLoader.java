package pl.edu.agh.to.familydistricts.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import pl.edu.agh.to.familydistricts.assignment.District;
import pl.edu.agh.to.familydistricts.assignment.DistrictBoundaryParser;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Granice 18 dzielnic z MSIP. Przy pierwszym użyciu pobiera je jednym zapytaniem i zapisuje w
 * pliku; kolejne uruchomienia czytają plik i nie łączą się z siecią.
 */
public final class DistrictBoundaryLoader {

  static final URI MSIP_DISTRICTS =
      URI.create(
          "https://msip.um.krakow.pl/arcgis/rest/services/Obserwatorium/Dzielnice/MapServer/0/query"
              + "?where=1%3D1&outFields=id_dzielni,nr_dzielni,nazwa&outSR=2180&f=json");

  private final Path cacheFile;
  private final JsonMapper mapper;
  private final Supplier<String> download;

  public DistrictBoundaryLoader(Path cacheFile, JsonMapper mapper, Supplier<String> download) {
    this.cacheFile = cacheFile;
    this.mapper = mapper;
    this.download = download;
  }

  /** Loader pobierający granice z MSIP przez HTTP. */
  public static DistrictBoundaryLoader fromMsip(Path cacheFile, JsonMapper mapper) {
    return new DistrictBoundaryLoader(cacheFile, mapper, DistrictBoundaryLoader::fetchFromMsip);
  }

  public List<District> load() {
    if (!Files.exists(cacheFile)) {
      save(download.get());
    }
    JsonNode response = mapper.readTree(cacheFile.toFile());
    if (response.path("exceededTransferLimit").asBoolean(false)) {
      throw new IllegalStateException("Odpowiedź MSIP jest ucięta (exceededTransferLimit)");
    }
    return DistrictBoundaryParser.parse(response.path("features"));
  }

  private void save(String body) {
    try {
      Files.createDirectories(cacheFile.toAbsolutePath().getParent());
      Files.writeString(cacheFile, body, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Nie można zapisać " + cacheFile, e);
    }
  }

  private static String fetchFromMsip() {
    try (HttpClient client = HttpClient.newHttpClient()) {
      HttpResponse<String> response =
          client.send(
              HttpRequest.newBuilder(MSIP_DISTRICTS).GET().build(),
              HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (response.statusCode() != 200) {
        throw new IllegalStateException("MSIP zwrócił status " + response.statusCode());
      }
      return response.body();
    } catch (IOException e) {
      throw new UncheckedIOException("Nie można pobrać granic dzielnic z MSIP", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Przerwano pobieranie granic dzielnic", e);
    }
  }
}
