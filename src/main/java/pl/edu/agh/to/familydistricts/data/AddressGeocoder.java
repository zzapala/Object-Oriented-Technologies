package pl.edu.agh.to.familydistricts.data;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import pl.edu.agh.to.familydistricts.assignment.Point;
import pl.edu.agh.to.familydistricts.domain.Address;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Współrzędne adresów z gotowego pliku geokodowania UUG ({@code uug.json}).
 *
 * <p>Adres dopasowujemy po ulicy, numerze i kodzie pocztowym, bez wielkości liter i spacji. W pliku
 * UUG zdarza się numer wklejony w nazwę ulicy ({@code "Barska 69/U6"}) albo lokal w numerze ({@code
 * "15 LU 1"}), więc ulica i numer są przed porównaniem oczyszczane. Gdy kod pocztowy się nie
 * zgadza, wystarczy ulica i numer, o ile pasuje dokładnie jeden punkt.
 */
public final class AddressGeocoder {

  /** Ulica z wklejonym numerem i lokalem, np. {@code "Barska 69/U6"}. */
  private static final Pattern STREET_WITH_NUMBER =
      Pattern.compile("^(.*\\D)\\s+(\\d+\\s?[A-Za-z]?)/.*$");

  /** Numer budynku na początku pola, np. {@code 15} z {@code "15 LU 1"} albo {@code "30 c"}. */
  private static final Pattern BUILDING = Pattern.compile("^(\\d+\\s?[A-Za-z]?)\\b");

  private final Map<String, Point> byFullKey;
  private final Map<String, List<Point>> byStreetAndBuilding;

  private AddressGeocoder(
      Map<String, Point> byFullKey, Map<String, List<Point>> byStreetAndBuilding) {
    this.byFullKey = Map.copyOf(byFullKey);
    this.byStreetAndBuilding = Map.copyOf(byStreetAndBuilding);
  }

  public static AddressGeocoder fromFile(File file, JsonMapper mapper) {
    return fromJson(mapper.readTree(file));
  }

  /**
   * @param entries tablica wyników geokodowania: {@code address{street, houseNumber, postcode}} i
   *     {@code point{x, y}}; wpisy bez punktu są pomijane
   */
  public static AddressGeocoder fromJson(JsonNode entries) {
    Map<String, Point> byFullKey = new HashMap<>();
    Map<String, List<Point>> byStreetAndBuilding = new HashMap<>();
    for (JsonNode entry : entries) {
      JsonNode point = entry.path("point");
      if (!point.isObject()) {
        continue;
      }
      JsonNode address = entry.path("address");
      String street = address.path("street").asString("");
      String building = address.path("houseNumber").asString("");
      Matcher withNumber = STREET_WITH_NUMBER.matcher(street);
      if (withNumber.matches()) {
        street = withNumber.group(1);
        building = building.isBlank() ? withNumber.group(2) : building;
      }
      Point location = new Point(point.path("x").asDouble(), point.path("y").asDouble());
      byFullKey.putIfAbsent(key(street, building, address.path("postcode").asString("")), location);
      List<Point> candidates =
          byStreetAndBuilding.computeIfAbsent(key(street, building, ""), k -> new ArrayList<>());
      if (!candidates.contains(location)) {
        candidates.add(location);
      }
    }
    return new AddressGeocoder(byFullKey, byStreetAndBuilding);
  }

  public Optional<Point> locate(Address address) {
    Point exact = byFullKey.get(key(address.street(), address.building(), address.postalCode()));
    if (exact != null) {
      return Optional.of(exact);
    }
    List<Point> candidates =
        byStreetAndBuilding.getOrDefault(key(address.street(), address.building(), ""), List.of());
    return candidates.size() == 1 ? Optional.of(candidates.getFirst()) : Optional.empty();
  }

  private static String key(String street, String building, String postcode) {
    return String.join(
        "|", normalize(street), normalize(buildingNumber(building)), normalize(postcode));
  }

  /**
   * Sam numer budynku, bez lokalu i dopisków, np. {@code "15 LU 1"} daje {@code "15"}, a {@code
   * "29A-B"} daje {@code "29A"}. Stosowane do adresów z obu stron, więc porównanie jest spójne.
   */
  private static String buildingNumber(String building) {
    if (building == null) {
      return "";
    }
    Matcher matcher = BUILDING.matcher(building.strip());
    return matcher.find() ? matcher.group(1) : building;
  }

  private static String normalize(String value) {
    return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
  }
}
