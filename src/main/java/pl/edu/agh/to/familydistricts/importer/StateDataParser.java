package pl.edu.agh.to.familydistricts.importer;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Wyciąga datę stanu i rok szkolny z opisów zbiorów. */
final class StateDateParser {

  private static final Map<String, Integer> MONTHS =
      Map.ofEntries(
          Map.entry("stycznia", 1),
          Map.entry("lutego", 2),
          Map.entry("marca", 3),
          Map.entry("kwietnia", 4),
          Map.entry("maja", 5),
          Map.entry("czerwca", 6),
          Map.entry("lipca", 7),
          Map.entry("sierpnia", 8),
          Map.entry("września", 9),
          Map.entry("października", 10),
          Map.entry("listopada", 11),
          Map.entry("grudnia", 12));

  private static final Pattern STATE_WITH_MONTH_NAME =
      Pattern.compile("stan na\\s+(\\d{1,2})\\s+(\\p{L}+)\\s+(\\d{4})", Pattern.CASE_INSENSITIVE);
  private static final List<Pattern> NUMERIC_DATES =
      List.of(
          Pattern.compile(
              "stan na\\s+(\\d{1,2})\\.(\\d{1,2})\\.(\\d{4})", Pattern.CASE_INSENSITIVE),
          Pattern.compile(
              "data aktualizacji:\\s*(\\d{1,2})\\.(\\d{1,2})\\.(\\d{4})",
              Pattern.CASE_INSENSITIVE));
  private static final Pattern DATE_IN_TABLE_NAME = Pattern.compile("(\\d{2})-(\\d{2})-(\\d{4})$");
  private static final Pattern SCHOOL_YEAR = Pattern.compile("\\((\\d{4})/(\\d{4})\\)");

  private StateDateParser() {}

  static Optional<LocalDate> fromDescription(String text) {
    Matcher matcher = STATE_WITH_MONTH_NAME.matcher(text);
    while (matcher.find()) {
      Integer month = MONTHS.get(matcher.group(2).toLowerCase(Locale.ROOT));
      if (month != null) {
        return Optional.of(
            LocalDate.of(
                Integer.parseInt(matcher.group(3)), month, Integer.parseInt(matcher.group(1))));
      }
    }
    for (Pattern pattern : NUMERIC_DATES) {
      Matcher numeric = pattern.matcher(text);
      if (numeric.find()) {
        return Optional.of(dayMonthYear(numeric));
      }
    }
    return Optional.empty();
  }

  static Optional<LocalDate> fromTableName(String tableName) {
    Matcher matcher = DATE_IN_TABLE_NAME.matcher(tableName);
    return matcher.find() ? Optional.of(dayMonthYear(matcher)) : Optional.empty();
  }

  static Optional<String> schoolYear(String title) {
    Matcher matcher = SCHOOL_YEAR.matcher(title);
    return matcher.find()
        ? Optional.of(matcher.group(1) + "/" + matcher.group(2).substring(2))
        : Optional.empty();
  }

  private static LocalDate dayMonthYear(Matcher matcher) {
    return LocalDate.of(
        Integer.parseInt(matcher.group(3)),
        Integer.parseInt(matcher.group(2)),
        Integer.parseInt(matcher.group(1)));
  }
}
