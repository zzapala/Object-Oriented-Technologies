package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Osiedla z częściami oznaczonymi literą (Nowa Huta): litera z numeru budynku przechodzi do nazwy
 * osiedla, jak w SIO ({@code Osiedle Centrum}, {@code E14} → {@code Osiedle Centrum E}, {@code
 * 14}).
 */
final class EstateSectionNormalizer {

  private static final String ESTATE = "Osiedle ";
  private static final Pattern ESTATE_SECTION = Pattern.compile("^([A-Za-z])(\\d+[A-Z]{0,2})$");

  /** Ulica i numer budynku po przeniesieniu litery części osiedla. */
  record StreetAndBuilding(String street, String building) {}

  StreetAndBuilding normalize(StreetAndBuilding address) {
    Matcher section = ESTATE_SECTION.matcher(address.building());
    if (!address.street().startsWith(ESTATE) || !section.matches()) {
      return address;
    }
    return new StreetAndBuilding(
        address.street() + " " + section.group(1).toUpperCase(Locale.ROOT), section.group(2));
  }
}
