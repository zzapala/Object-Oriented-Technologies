package pl.edu.agh.to.familydistricts.assignment;

import java.util.Locale;
import java.util.Map;

/** Zamiana numerów rzymskich na liczby. Obsługuje zapis standardowy, np. IV, IX, XIV. */
public final class RomanNumeral {

  private static final Map<Character, Integer> VALUES =
      Map.of('I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000);

  private RomanNumeral() {}

  public static int toInt(String roman) {
    String normalized = roman.strip().toUpperCase(Locale.ROOT);
    if (normalized.isEmpty()) {
      throw new IllegalArgumentException("Pusty numer rzymski");
    }
    int total = 0;
    for (int i = 0; i < normalized.length(); i++) {
      int value = valueOf(normalized.charAt(i), roman);
      boolean subtractive =
          i + 1 < normalized.length() && value < valueOf(normalized.charAt(i + 1), roman);
      total += subtractive ? -value : value;
    }
    if (!toRoman(total).equals(normalized)) {
      throw new IllegalArgumentException("Niepoprawny numer rzymski: " + roman);
    }
    return total;
  }

  public static String toRoman(int number) {
    if (number <= 0 || number >= 4000) {
      throw new IllegalArgumentException("Poza zakresem numerów rzymskich: " + number);
    }
    int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    String[] symbols = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
    StringBuilder result = new StringBuilder();
    int rest = number;
    for (int i = 0; i < values.length; i++) {
      while (rest >= values[i]) {
        result.append(symbols[i]);
        rest -= values[i];
      }
    }
    return result.toString();
  }

  private static int valueOf(char symbol, String roman) {
    Integer value = VALUES.get(symbol);
    if (value == null) {
      throw new IllegalArgumentException("Niepoprawny numer rzymski: " + roman);
    }
    return value;
  }
}
