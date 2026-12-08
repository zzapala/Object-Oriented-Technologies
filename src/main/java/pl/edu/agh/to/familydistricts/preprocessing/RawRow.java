package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.HashMap;
import java.util.Map;
import tools.jackson.databind.JsonNode;

/**
 * Wiersz surowego zbioru. Nazwy kolumn są porównywane bez spacji na brzegach, bo w tabelach portalu
 * ta sama kolumna bywa zapisana jako {@code "Liczba miejsc"} i {@code "Liczba miejsc "}.
 */
public final class RawRow {

  private final Map<String, JsonNode> fields = new HashMap<>();

  public RawRow(JsonNode row) {
    for (Map.Entry<String, JsonNode> field : row.properties()) {
      fields.put(field.getKey().strip(), field.getValue());
    }
  }

  /** Tekst bez spacji na brzegach; {@code null}, jeśli pola nie ma albo jest puste. */
  public String text(String field) {
    JsonNode value = fields.get(field);
    if (value == null || value.isNull()) {
      return null;
    }
    String text =
        value.canConvertToExactIntegral() ? value.bigIntegerValue().toString() : value.asString();
    return text.isBlank() ? null : text.strip();
  }

  public String requiredText(String field) {
    String text = text(field);
    if (text == null) {
      throw new IllegalArgumentException("brak wartości w kolumnie " + field);
    }
    return text;
  }

  /** Liczba całkowita; puste pole daje 0. */
  public int intOrZero(String field) {
    JsonNode value = fields.get(field);
    if (value == null || value.isNull()) {
      return 0;
    }
    return toInt(field, value);
  }

  public int requiredInt(String field) {
    JsonNode value = fields.get(field);
    if (value == null || value.isNull()) {
      throw new IllegalArgumentException("brak wartości w kolumnie " + field);
    }
    return toInt(field, value);
  }

  /** Liczba, także ułamkowa, np. powierzchnia w hektarach. */
  public double requiredDouble(String field) {
    JsonNode value = fields.get(field);
    if (value == null || !value.isNumber()) {
      throw new IllegalArgumentException(
          "w kolumnie " + field + " jest " + value + ", a powinna być liczba");
    }
    return value.doubleValue();
  }

  public Iterable<String> fieldNames() {
    return fields.keySet();
  }

  private static int toInt(String field, JsonNode value) {
    if (!value.isNumber() || !value.canConvertToExactIntegral()) {
      throw new IllegalArgumentException(
          "w kolumnie " + field + " jest " + value + ", a powinna być liczba całkowita");
    }
    return value.intValue();
  }
}
