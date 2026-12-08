package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import pl.edu.agh.to.familydistricts.domain.Address;

/**
 * Sprowadza adresy z SIO i z portalu UMK do jednej postaci.
 *
 * <ul>
 *   <li>Ulica: bez przedrostka {@code ul.}; {@code os.}, {@code al.} i {@code pl.} zamienione na
 *       pełne słowo, jak w danych portalu ({@code os. Osiedle Avia} → {@code Osiedle Avia}). Numer
 *       wpisany w polu ulicy ({@code Barska 69/U6}) przenoszony jest do numeru budynku i lokalu,
 *       jeśli tamte pola są puste.
 *   <li>Numer budynku: bez spacji przed literą i z wielką literą ({@code 14 a} → {@code 14A});
 *       część po ukośniku albo oznaczenie lokalu użytkowego ({@code 3/LU1}, {@code 15 LU 1}) trafia
 *       do numeru lokalu. Nietypowe zapisy (np. {@code 14 bud. C}) zostają bez zmian.
 *   <li>Osiedla z częściami oznaczonymi literą (Nowa Huta): litera z numeru budynku przechodzi do
 *       nazwy osiedla, jak w SIO ({@code Osiedle Centrum}, {@code E14} → {@code Osiedle Centrum E},
 *       {@code 14}).
 *   <li>Miejscowość: bez nazwy dawnej dzielnicy z SIO ({@code Kraków-Podgórze} → {@code Kraków}).
 *   <li>Wszystkie pola: bez spacji na brzegach i podwójnych spacji.
 * </ul>
 */
public final class AddressNormalizer {

  private static final Pattern WHITESPACE = Pattern.compile("[\\s\\u00A0]+");
  private static final Pattern STREET_PREFIX =
      Pattern.compile("^(ul|al|os|pl)\\.\\s*", Pattern.CASE_INSENSITIVE);
  private static final Map<String, String> PREFIX_WORDS =
      Map.of("al", "Aleja", "os", "Osiedle", "pl", "Plac");
  private static final Pattern NUMBER_IN_STREET =
      Pattern.compile("^(.+?)\\s+(\\d+\\s?[A-Za-z]{0,2})/(.+)$");
  private static final Pattern BUILDING_WITH_UNIT = Pattern.compile("^([^/]+)/(.+)$");
  private static final Pattern BUILDING_WITH_COMMERCIAL_UNIT =
      Pattern.compile("^(\\d+)\\s+((?:LU|U|L)\\s*\\d.*)$", Pattern.CASE_INSENSITIVE);
  private static final Pattern BUILDING_WITH_LETTER =
      Pattern.compile("^(\\d+)\\s*([A-Za-z]{1,2}(?:-[A-Za-z])?)$");
  private static final String ESTATE = "Osiedle ";
  private static final Pattern ESTATE_SECTION = Pattern.compile("^([A-Za-z])(\\d+[A-Z]{0,2})$");
  private static final Pattern CITY_WITH_DISTRICT = Pattern.compile("^(\\p{L}+)\\s*-.*$");

  private AddressNormalizer() {}

  /**
   * @param street ulica, także z przedrostkiem lub numerem
   * @param building numer budynku; może zawierać numer lokalu albo być pusty, jeśli numer jest w
   *     polu ulicy
   * @param unit numer lokalu; może być pusty
   * @param postalCode kod pocztowy
   * @param city miejscowość, także w postaci {@code Kraków-Podgórze}
   */
  public static Address normalize(
      String street, String building, String unit, String postalCode, String city) {
    String normalizedStreet = normalizeStreetPrefix(clean(street));
    String normalizedBuilding = clean(building);
    String normalizedUnit = clean(unit);

    Matcher numberInStreet =
        NUMBER_IN_STREET.matcher(normalizedStreet == null ? "" : normalizedStreet);
    if (numberInStreet.matches()) {
      normalizedStreet = numberInStreet.group(1);
      normalizedBuilding = firstNonNull(normalizedBuilding, numberInStreet.group(2));
      normalizedUnit = firstNonNull(normalizedUnit, clean(numberInStreet.group(3)));
    }

    BuildingNumber buildingNumber = splitBuilding(normalizedBuilding);
    String buildingOnly = buildingNumber.building();
    Matcher estateSection = ESTATE_SECTION.matcher(buildingOnly == null ? "" : buildingOnly);
    if (normalizedStreet != null
        && normalizedStreet.startsWith(ESTATE)
        && estateSection.matches()) {
      normalizedStreet = normalizedStreet + " " + estateSection.group(1).toUpperCase(Locale.ROOT);
      buildingOnly = estateSection.group(2);
    }
    return new Address(
        normalizedStreet,
        buildingOnly,
        firstNonNull(normalizedUnit, buildingNumber.unit()),
        clean(postalCode),
        normalizeCity(clean(city)));
  }

  private static String normalizeStreetPrefix(String street) {
    if (street == null) {
      return null;
    }
    Matcher prefix = STREET_PREFIX.matcher(street);
    if (!prefix.find()) {
      return street;
    }
    String rest = street.substring(prefix.end());
    String word = PREFIX_WORDS.get(prefix.group(1).toLowerCase(Locale.ROOT));
    if (word == null || rest.regionMatches(true, 0, word, 0, word.length())) {
      return rest;
    }
    return word + " " + rest;
  }

  private static BuildingNumber splitBuilding(String building) {
    if (building == null) {
      return new BuildingNumber(null, null);
    }
    String number = building;
    String unit = null;
    Matcher withUnit = BUILDING_WITH_UNIT.matcher(number);
    Matcher withCommercialUnit = BUILDING_WITH_COMMERCIAL_UNIT.matcher(number);
    if (withUnit.matches()) {
      number = withUnit.group(1).strip();
      unit = withUnit.group(2).strip();
    } else if (withCommercialUnit.matches()) {
      number = withCommercialUnit.group(1);
      unit = withCommercialUnit.group(2);
    }
    Matcher withLetter = BUILDING_WITH_LETTER.matcher(number);
    if (withLetter.matches()) {
      number = withLetter.group(1) + withLetter.group(2).toUpperCase(Locale.ROOT);
    }
    return new BuildingNumber(number, unit);
  }

  private static String normalizeCity(String city) {
    if (city == null) {
      return null;
    }
    Matcher withDistrict = CITY_WITH_DISTRICT.matcher(city);
    return withDistrict.matches() ? withDistrict.group(1) : city;
  }

  /**
   * Przycina spacje i zastępuje ciągi białych znaków, także twardych spacji, jedną spacją; pusty
   * tekst daje null.
   */
  public static String clean(String value) {
    if (value == null) {
      return null;
    }
    String cleaned = WHITESPACE.matcher(value).replaceAll(" ").strip();
    return cleaned.isEmpty() ? null : cleaned;
  }

  private static String firstNonNull(String first, String second) {
    return first != null ? first : second;
  }

  private record BuildingNumber(String building, String unit) {}
}
