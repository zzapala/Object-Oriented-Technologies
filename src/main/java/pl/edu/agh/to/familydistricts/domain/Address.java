package pl.edu.agh.to.familydistricts.domain;

import java.util.regex.Pattern;

/**
 * Adres placówki w jednolitej postaci, wspólnej dla danych z SIO i z portalu UMK.
 *
 * @param street nazwa ulicy bez przedrostka „ul.”; osiedla, aleje i place z pełnym słowem, np.
 *     {@code Osiedle Avia}
 * @param building numer budynku, np. {@code 14A}
 * @param unit numer lokalu; {@code null}, jeśli źródło go nie podaje
 * @param postalCode kod pocztowy, np. {@code 31-216}
 * @param city miejscowość, np. {@code Kraków}
 */
public record Address(String street, String building, String unit, String postalCode, String city) {

  private static final Pattern KRAKOW_POSTAL_CODE = Pattern.compile("3[01]-\\d{3}");

  public Address {
    requireText(street, "street");
    requireText(building, "building");
    requireText(postalCode, "postalCode");
    requireText(city, "city");
  }

  /** Czy kod pocztowy należy do Krakowa (30-xxx albo 31-xxx). */
  public boolean hasKrakowPostalCode() {
    return KRAKOW_POSTAL_CODE.matcher(postalCode).matches();
  }

  private static void requireText(String value, String name) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(name + " nie może być puste");
    }
  }
}
