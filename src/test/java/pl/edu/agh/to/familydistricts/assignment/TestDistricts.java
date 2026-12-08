package pl.edu.agh.to.familydistricts.assignment;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Dane testowe: zapisana odpowiedź MSIP z granicami dzielnic i wyniki geokodowania UUG. */
final class TestDistricts {

  static final JsonMapper MAPPER = JsonMapper.builder().build();

  private static List<District> districts;

  private TestDistricts() {}

  static synchronized List<District> districts() {
    if (districts == null) {
      districts = DistrictBoundaryParser.parse(msipFeatures());
    }
    return districts;
  }

  static DistrictLocator locator() {
    return new DistrictLocator(districts());
  }

  static District district(int number) {
    return districts().get(number - 1);
  }

  static JsonNode msipFeatures() {
    return readResource("/assignment/dzielnice-msip.json").get("features");
  }

  static JsonNode geocodedAddresses() {
    return readResource("/assignment/uug.json");
  }

  static JsonNode readResource(String path) {
    try (InputStream in = TestDistricts.class.getResourceAsStream(path)) {
      if (in == null) {
        throw new IllegalStateException("Brak zasobu " + path);
      }
      return MAPPER.readTree(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
