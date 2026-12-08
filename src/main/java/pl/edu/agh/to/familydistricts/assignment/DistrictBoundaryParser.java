package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import tools.jackson.databind.JsonNode;

/**
 * Zamienia obiekty ({@code features}) warstwy dzielnic z MSIP na listę {@link District}. Oczekuje
 * atrybutów {@code id_dzielni}, {@code nr_dzielni}, {@code nazwa} i geometrii {@code rings} w
 * EPSG:2180.
 */
public final class DistrictBoundaryParser {

  public static final int DISTRICT_COUNT = 18;

  private DistrictBoundaryParser() {}

  /**
   * @param features tablica {@code features}, np. {@code DatasetSnapshot.data()} zbioru dzielnic
   * @return dzielnice posortowane po numerze
   */
  public static List<District> parse(JsonNode features) {
    if (!features.isArray()) {
      throw new IllegalArgumentException("Oczekiwano tablicy obiektów warstwy dzielnic");
    }
    List<District> districts = new ArrayList<>();
    for (JsonNode feature : features) {
      districts.add(parseFeature(feature));
    }
    validate(districts);
    districts.sort(Comparator.comparingInt(District::number));
    return List.copyOf(districts);
  }

  private static District parseFeature(JsonNode feature) {
    JsonNode attributes = feature.path("attributes");
    int number = attributes.path("id_dzielni").asInt(-1);
    String roman = attributes.path("nr_dzielni").asString("").strip();
    String name = attributes.path("nazwa").asString("").strip();
    if (RomanNumeral.toInt(roman) != number) {
      throw new IllegalArgumentException(
          "Niezgodny numer dzielnicy: id_dzielni=%d, nr_dzielni=%s".formatted(number, roman));
    }
    return new District(number, roman, name, parseRings(feature.path("geometry").path("rings")));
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

  private static void validate(List<District> districts) {
    long distinctNumbers = districts.stream().mapToInt(District::number).distinct().count();
    if (districts.size() != DISTRICT_COUNT || distinctNumbers != DISTRICT_COUNT) {
      throw new IllegalArgumentException(
          "Oczekiwano %d różnych dzielnic, jest %d (różnych numerów: %d)"
              .formatted(DISTRICT_COUNT, districts.size(), distinctNumbers));
    }
  }
}
