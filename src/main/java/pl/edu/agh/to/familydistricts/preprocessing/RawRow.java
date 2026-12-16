package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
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

  /** Tekst bez spacji na brzegach; pusty, jeśli pola nie ma albo jest puste. */
  public Optional<String> text(String field) {
    return value(field)
        .map(
            value ->
                value.canConvertToExactIntegral()
                    ? value.bigIntegerValue().toString()
                    : value.asString())
        .map(String::strip)
        .filter(text -> !text.isEmpty());
  }

  public String requiredText(String field) {
    return text(field).orElseThrow(() -> InvalidRowException.missingValue(field));
  }

  /** Liczba całkowita; puste pole daje 0. */
  public int intOrZero(String field) {
    return value(field).map(value -> toInt(field, value)).orElse(0);
  }

  public int requiredInt(String field) {
    return value(field)
        .map(value -> toInt(field, value))
        .orElseThrow(() -> InvalidRowException.missingValue(field));
  }

  public double requiredDouble(String field) {
    JsonNode value = fields.get(field);
    if (value == null || !value.isNumber()) {
      throw new InvalidRowException(
          "w kolumnie " + field + " jest " + value + ", a powinna być liczba");
    }
    return value.doubleValue();
  }

  public Iterable<String> fieldNames() {
    return fields.keySet();
  }

  private Optional<JsonNode> value(String field) {
    return Optional.ofNullable(fields.get(field)).filter(value -> !value.isNull());
  }

  private static int toInt(String field, JsonNode value) {
    if (!value.isNumber() || !value.canConvertToExactIntegral()) {
      throw new InvalidRowException(
          "w kolumnie " + field + " jest " + value + ", a powinna być liczba całkowita");
    }
    return value.intValue();
  }
}
