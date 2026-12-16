package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Numer budynku i lokalu wpisany w pole ulicy, np. {@code Barska 69/U6} → ulica {@code Barska},
 * budynek {@code 69}, lokal {@code U6}.
 */
record NumberInStreet(String street, String building, String unit) {

  private static final Pattern NUMBER_IN_STREET =
      Pattern.compile("^(.+?)\\s+(\\d+\\s?[A-Za-z]{0,2})/\\s*(\\S.*)$");

  /** Pusty, jeśli w polu ulicy nie ma numeru z ukośnikiem. */
  static Optional<NumberInStreet> find(String street) {
    Matcher matcher = NUMBER_IN_STREET.matcher(street);
    if (!matcher.matches()) {
      return Optional.empty();
    }
    return Optional.of(
        new NumberInStreet(matcher.group(1), matcher.group(2), matcher.group(3).strip()));
  }
}
