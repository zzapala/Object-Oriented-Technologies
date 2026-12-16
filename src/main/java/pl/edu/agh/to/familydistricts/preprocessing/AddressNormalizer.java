package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Optional;
import java.util.regex.Pattern;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.preprocessing.EstateSectionNormalizer.StreetAndBuilding;

/**
 * Sprowadza adresy z SIO i z portalu UMK do jednej postaci. Każdą część adresu normalizuje osobna
 * strategia:
 *
 * <ul>
 *   <li>{@link StreetNormalizer}: przedrostek ulicy;
 *   <li>{@link NumberInStreet}: numer wpisany w polu ulicy ({@code Barska 69/U6}), przenoszony do
 *       numeru budynku i lokalu, jeśli tamte pola są puste;
 *   <li>{@link BuildingNumberNormalizer}: numer budynku i lokal zapisany w numerze budynku;
 *   <li>{@link EstateSectionNormalizer}: litera części osiedla przenoszona do nazwy osiedla;
 *   <li>{@link CityNormalizer}: miejscowość bez nazwy dawnej dzielnicy.
 * </ul>
 *
 * Wszystkie pola są bez spacji na brzegach i podwójnych spacji.
 */
public final class AddressNormalizer {

  private static final Pattern WHITESPACE = Pattern.compile("[\\s\\u00A0]+");

  private static final StreetNormalizer STREETS = new StreetNormalizer();
  private static final BuildingNumberNormalizer BUILDINGS = new BuildingNumberNormalizer();
  private static final EstateSectionNormalizer ESTATES = new EstateSectionNormalizer();
  private static final CityNormalizer CITIES = new CityNormalizer();

  private AddressNormalizer() {}

  /**
   * Adres z kolumn wiersza. Numer budynku może być pusty, jeśli jest w polu ulicy; numer lokalu
   * może być pusty.
   *
   * @throws InvalidRowException gdy brakuje ulicy, numeru budynku, kodu pocztowego albo
   *     miejscowości
   */
  public static Address normalize(RawRow row, AddressColumns columns) {
    String street = STREETS.normalize(requiredText(row, columns.street()));
    Optional<NumberInStreet> numberInStreet = NumberInStreet.find(street);
    String building =
        text(row, columns.building())
            .or(() -> numberInStreet.map(NumberInStreet::building))
            .orElseThrow(() -> InvalidRowException.missingValue(columns.building()));
    StreetAndBuilding place =
        ESTATES.normalize(
            new StreetAndBuilding(
                numberInStreet.map(NumberInStreet::street).orElse(street),
                BUILDINGS.number(building)));
    Optional<String> unit =
        text(row, columns.unit())
            .or(() -> numberInStreet.map(NumberInStreet::unit))
            .or(() -> BUILDINGS.unit(building));
    return new Address(
        place.street(),
        place.building(),
        unit,
        requiredText(row, columns.postalCode()),
        CITIES.normalize(requiredText(row, columns.city())));
  }

  /** Przycina spacje i zastępuje ciągi białych znaków, także twardych spacji, jedną spacją. */
  public static String clean(String value) {
    return WHITESPACE.matcher(value).replaceAll(" ").strip();
  }

  private static Optional<String> text(RawRow row, String column) {
    return row.text(column).map(AddressNormalizer::clean).filter(text -> !text.isEmpty());
  }

  private static String requiredText(RawRow row, String column) {
    return text(row, column).orElseThrow(() -> InvalidRowException.missingValue(column));
  }
}
