package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Miejscowość bez nazwy dawnej dzielnicy z SIO ({@code Kraków-Podgórze} → {@code Kraków}). */
final class CityNormalizer {

  private static final Pattern CITY_WITH_DISTRICT = Pattern.compile("^(\\p{L}+)\\s*-.*$");

  String normalize(String city) {
    Matcher withDistrict = CITY_WITH_DISTRICT.matcher(city);
    return withDistrict.matches() ? withDistrict.group(1) : city;
  }
}
