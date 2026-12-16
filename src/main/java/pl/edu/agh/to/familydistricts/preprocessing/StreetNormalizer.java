package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ulica bez przedrostka {@code ul.}; {@code os.}, {@code al.} i {@code pl.} zamienione na pełne
 * słowo, jak w danych portalu ({@code os. Osiedle Avia} → {@code Osiedle Avia}, {@code os.
 * Kolorowe} → {@code Osiedle Kolorowe}).
 */
final class StreetNormalizer {

  private static final Pattern STREET_PREFIX =
      Pattern.compile("^(ul|al|os|pl)\\.\\s*", Pattern.CASE_INSENSITIVE);
  private static final Map<String, String> PREFIX_WORDS =
      Map.of("al", "Aleja", "os", "Osiedle", "pl", "Plac");

  String normalize(String street) {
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
}
