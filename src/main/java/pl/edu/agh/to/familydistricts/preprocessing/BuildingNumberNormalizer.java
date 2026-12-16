package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Numer budynku bez spacji przed literą i z wielką literą ({@code 14 a} → {@code 14A}); część po
 * ukośniku albo oznaczenie lokalu użytkowego ({@code 3/LU1}, {@code 15 LU 1}) to numer lokalu.
 * Nietypowe zapisy (np. {@code 14 bud. C}) zostają bez zmian.
 */
final class BuildingNumberNormalizer {

  private static final Pattern WITH_UNIT = Pattern.compile("^([^/]+)/(.+)$");
  private static final Pattern WITH_COMMERCIAL_UNIT =
      Pattern.compile("^(\\d+)\\s+((?:LU|U|L)\\s*\\d.*)$", Pattern.CASE_INSENSITIVE);
  private static final Pattern WITH_LETTER =
      Pattern.compile("^(\\d+)\\s*([A-Za-z]{1,2}(?:-[A-Za-z])?)$");

  /** Sam numer budynku, bez lokalu. */
  String number(String building) {
    String number = split(building).map(BuildingAndUnit::building).orElse(building);
    Matcher withLetter = WITH_LETTER.matcher(number);
    return withLetter.matches()
        ? withLetter.group(1) + withLetter.group(2).toUpperCase(Locale.ROOT)
        : number;
  }

  /** Numer lokalu zapisany w numerze budynku; pusty, jeśli go tam nie ma. */
  Optional<String> unit(String building) {
    return split(building).map(BuildingAndUnit::unit);
  }

  private static Optional<BuildingAndUnit> split(String building) {
    Matcher withUnit = WITH_UNIT.matcher(building);
    if (withUnit.matches()) {
      return Optional.of(new BuildingAndUnit(withUnit.group(1).strip(), withUnit.group(2).strip()));
    }
    Matcher withCommercialUnit = WITH_COMMERCIAL_UNIT.matcher(building);
    if (withCommercialUnit.matches()) {
      return Optional.of(
          new BuildingAndUnit(withCommercialUnit.group(1), withCommercialUnit.group(2)));
    }
    return Optional.empty();
  }

  private record BuildingAndUnit(String building, String unit) {}
}
