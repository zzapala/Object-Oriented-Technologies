package pl.edu.agh.to.familydistricts.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Adres placówki w jednolitej postaci, wspólnej dla danych z SIO i z portalu UMK.
 *
 * @param street nazwa ulicy bez przedrostka „ul.”; osiedla, aleje i place z pełnym słowem, np.
 *     {@code Osiedle Avia}
 * @param building numer budynku, np. {@code 14A}
 * @param unit numer lokalu; pusty, jeśli źródło go nie podaje
 */
public record Address(
    String street, String building, Optional<String> unit, String postalCode, String city) {

  private static final Pattern KRAKOW_POSTAL_CODE = Pattern.compile("3[01]-\\d{3}");

  public Address {
    requireText(street, "street");
    requireText(building, "building");
    Objects.requireNonNull(unit, "unit");
    requireText(postalCode, "postalCode");
    requireText(city, "city");
  }

  /** Adres bez numeru lokalu. */
  public Address(String street, String building, String postalCode, String city) {
    this(street, building, Optional.empty(), postalCode, city);
  }

  public boolean hasKrakowPostalCode() {
    return KRAKOW_POSTAL_CODE.matcher(postalCode).matches();
  }

  private static void requireText(String value, String name) {
    if (value == null || value.isBlank()) {
      throw new InvalidRecordException(name + " nie może być puste");
    }
  }
}
