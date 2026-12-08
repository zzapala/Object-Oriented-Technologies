package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import pl.edu.agh.to.familydistricts.domain.District;
import tools.jackson.databind.JsonNode;

/**
 * Zamienia obiekty ({@code features}) warstwy dzielnic z MSIP na granice dzielnic. Oczekuje
 * atrybutów {@code id_dzielni} i {@code nr_dzielni} oraz geometrii {@code rings} w EPSG:2180.
 */
public final class DistrictBoundaryParser {

  private DistrictBoundaryParser() {}

  /**
   * @param features tablica {@code features}, np. {@code DatasetSnapshot.data()} zbioru dzielnic
   * @return granice wszystkich 18 dzielnic, w kolejności numerów
   */
  public static List<DistrictBoundary> parse(JsonNode features) {
    if (!features.isArray()) {
      throw new IllegalArgumentException("Oczekiwano tablicy obiektów warstwy dzielnic");
    }
    List<DistrictBoundary> boundaries = new ArrayList<>();
    for (JsonNode feature : features) {
      boundaries.add(parseFeature(feature));
    }
    validate(boundaries);
    boundaries.sort(Comparator.comparing(DistrictBoundary::district));
    return List.copyOf(boundaries);
  }

  private static DistrictBoundary parseFeature(JsonNode feature) {
    JsonNode attributes = feature.path("attributes");
    District district = District.fromNumber(attributes.path("id_dzielni").asInt(-1));
    String roman = attributes.path("nr_dzielni").asString("").strip();
    if (!district.name().equals(roman)) {
      throw new IllegalArgumentException(
          "Niezgodny numer dzielnicy: id_dzielni=%d, nr_dzielni=%s"
              .formatted(district.number(), roman));
    }
    return new DistrictBoundary(district, parseRings(feature.path("geometry").path("rings")));
  }

  private static Polygon parseRings(JsonNode ringsNode) {
    List<List<Point>> rings = new ArrayList<>();
    for (JsonNode ringNode : ringsNode) {
      List<Point> ring = new ArrayList<>();
      for (JsonNode coordinates : ringNode) {
        ring.add(new Point(coordinates.get(0).asDouble(), coordinates.get(1).asDouble()));
      }
      rings.add(ring);
    }
    return new Polygon(rings);
  }

  private static void validate(List<DistrictBoundary> boundaries) {
    long distinct = boundaries.stream().map(DistrictBoundary::district).distinct().count();
    int expected = District.values().length;
    if (boundaries.size() != expected || distinct != expected) {
      throw new IllegalArgumentException(
          "Oczekiwano %d różnych dzielnic, jest %d (różnych: %d)"
              .formatted(expected, boundaries.size(), distinct));
    }
  }
}
