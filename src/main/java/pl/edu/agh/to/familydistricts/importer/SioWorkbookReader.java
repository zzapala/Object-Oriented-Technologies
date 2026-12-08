package pl.edu.agh.to.familydistricts.importer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * Czyta arkusz SIO i zwraca tylko placówki z powiatu „m. Kraków”, tylko z potrzebnymi kolumnami.
 * Dane kontaktowe (telefon, e-mail, www) i organ prowadzący nie są odczytywane.
 */
final class SioWorkbookReader {

  static final String KRAKOW = "m. Kraków";
  static final String DISTRICT_COLUMN = "Powiat";
  static final String RSPO_COLUMN = "RSPO";
  static final List<String> TEXT_COLUMNS =
      List.of(
          RSPO_COLUMN,
          "NazwaPlacowki",
          "Ulica",
          "nrDomu",
          "nrLokalu",
          "kodPocztowy",
          "Miejscowosc",
          "TypPodmiotu",
          "SpecyfikaSzkoly",
          "Publicznosc");
  static final List<String> NUMBER_COLUMNS =
      List.of(
          "lb_miejsc",
          "lb_oddzialow",
          "lb_ucz_ogolem",
          "2 lata ogółem",
          "3 lata ogółem",
          "4 lata ogółem",
          "5 lat ogółem",
          "6 lat ogółem",
          "7 lat ogółem",
          "8 lat ogółem",
          "9 lat ogółem");

  private SioWorkbookReader() {}

  static ArrayNode readKrakowRows(byte[] file) {
    try (ReadableWorkbook workbook = new ReadableWorkbook(new ByteArrayInputStream(file));
        Stream<Row> rows = workbook.getFirstSheet().openStream()) {
      Iterator<Row> iterator = rows.iterator();
      if (!iterator.hasNext()) {
        throw new DataImportException("Arkusz SIO jest pusty");
      }
      Map<String, Integer> header = header(iterator.next());
      ArrayNode result = JsonNodeFactory.instance.arrayNode();
      while (iterator.hasNext()) {
        Row row = iterator.next();
        if (KRAKOW.equals(text(row, header.get(DISTRICT_COLUMN)))) {
          result.add(toJson(row, header));
        }
      }
      if (result.isEmpty()) {
        throw new DataImportException("Arkusz SIO nie zawiera placówek z powiatu " + KRAKOW);
      }
      return result;
    } catch (IOException e) {
      throw new DataImportException("Nie można odczytać pliku XLSX z SIO", e);
    }
  }

  private static Map<String, Integer> header(Row row) {
    Map<String, Integer> columns = new HashMap<>();
    for (int i = 0; i < row.getCellCount(); i++) {
      columns.putIfAbsent(text(row, i), i);
    }
    List<String> missing =
        Stream.of(List.of(DISTRICT_COLUMN), TEXT_COLUMNS, NUMBER_COLUMNS)
            .flatMap(List::stream)
            .filter(name -> !columns.containsKey(name))
            .toList();
    if (!missing.isEmpty()) {
      throw new DataImportException("W arkuszu SIO brakuje kolumn: " + missing);
    }
    return columns;
  }

  private static ObjectNode toJson(Row row, Map<String, Integer> header) {
    ObjectNode node = JsonNodeFactory.instance.objectNode();
    for (String column : TEXT_COLUMNS) {
      String value = text(row, header.get(column));
      node.put(column, value.isBlank() ? null : value.strip());
    }
    if (node.path(RSPO_COLUMN).isNull()) {
      throw new DataImportException(
          "Wiersz %d arkusza SIO nie ma numeru RSPO".formatted(row.getRowNum()));
    }
    for (String column : NUMBER_COLUMNS) {
      node.put(column, number(row, header.get(column), column));
    }
    return node;
  }

  private static Integer number(Row row, int index, String column) {
    String value = text(row, index);
    if (value.isBlank()) {
      return null;
    }
    try {
      return new BigDecimal(value.strip()).intValueExact();
    } catch (ArithmeticException | NumberFormatException e) {
      throw new DataImportException(
          "Wiersz %d, kolumna %s: '%s' nie jest liczbą całkowitą"
              .formatted(row.getRowNum(), column, value),
          e);
    }
  }

  private static String text(Row row, int index) {
    return row.getOptionalCell(index).map(Cell::getText).orElse("");
  }
}
