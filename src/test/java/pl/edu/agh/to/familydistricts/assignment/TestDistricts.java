package pl.edu.agh.to.familydistricts.assignment;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Dane testowe: zapisana odpowiedź MSIP z granicami dzielnic i wyniki geokodowania UUG. */
public final class TestDistricts {

  public static final JsonMapper MAPPER = JsonMapper.builder().build();

  private static List<District> districts;

  private TestDistricts() {}

  public static synchronized List<District> districts() {
    if (districts == null) {
      districts = DistrictBoundaryParser.parse(msipFeatures());
    }
    return districts;
  }

  public static DistrictLocator locator() {
    return new DistrictLocator(districts());
  }

  public static District district(int number) {
    return districts().get(number - 1);
  }

  public static JsonNode msipFeatures() {
    return readResource("/assignment/dzielnice-msip.json").get("features");
  }

  public static JsonNode geocodedAddresses() {
    return readResource("/assignment/uug.json");
  }

  public static JsonNode readResource(String path) {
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
