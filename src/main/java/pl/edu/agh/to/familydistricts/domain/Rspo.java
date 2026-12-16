package pl.edu.agh.to.familydistricts.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Numer w Rejestrze Szkół i Placówek Oświatowych. Numery porównuje się jak liczby, więc {@code 999}
 * jest przed {@code 1000}. W plikach JSON zapisywany jako tekst, np. {@code "3786"}.
 */
public record Rspo(long number) implements Comparable<Rspo> {

  private static final Pattern DIGITS = Pattern.compile("\\d{1,18}");

  public Rspo {
    if (number <= 0) {
      throw new InvalidRecordException("numer RSPO musi być dodatni: " + number);
    }
  }

  /** Numer z tekstu, np. {@code "3786"}; pusty, jeśli tekst nie jest numerem RSPO. */
  public static Optional<Rspo> parse(String text) {
    String stripped = text.strip();
    if (!DIGITS.matcher(stripped).matches() || Long.parseLong(stripped) <= 0) {
      return Optional.empty();
    }
    return Optional.of(new Rspo(Long.parseLong(stripped)));
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static Rspo of(String text) {
    return parse(text)
        .orElseThrow(() -> new InvalidRecordException("niepoprawny numer RSPO: " + text));
  }

  @Override
  public int compareTo(Rspo other) {
    return Long.compare(number, other.number);
  }

  @JsonValue
  @Override
  public String toString() {
    return Long.toString(number);
  }
}
