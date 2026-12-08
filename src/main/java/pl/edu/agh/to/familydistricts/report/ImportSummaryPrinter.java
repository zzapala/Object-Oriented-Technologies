package pl.edu.agh.to.familydistricts.report;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import pl.edu.agh.to.familydistricts.assignment.AssignmentResult;
import pl.edu.agh.to.familydistricts.assignment.District;
import pl.edu.agh.to.familydistricts.assignment.MultiDistrictArea;
import pl.edu.agh.to.familydistricts.assignment.ParkAssignment;
import pl.edu.agh.to.familydistricts.assignment.Unassigned;

/**
 * Wypisuje w terminalu podsumowanie importu: wiersz dla każdej z 18 dzielnic, wiersz zbiorczy,
 * rekordy nieprzypisane i kontrolę, czy przypisane + nieprzypisane = zaimportowane.
 */
public final class ImportSummaryPrinter {

  private static final Locale POLISH = Locale.forLanguageTag("pl");
  private static final String ROW_FORMAT = "%-32s %9s %7s %6s %13s %6s %11s %10s %10s%n";

  private final PrintStream out;

  public ImportSummaryPrinter(PrintStream out) {
    this.out = out;
  }

  public void print(
      AssignmentResult<?> kindergartens,
      AssignmentResult<? extends HasPlaces> nurseries,
      AssignmentResult<? extends HasPlaces> clubs,
      ParkAssignment<? extends MultiDistrictArea> parks,
      AssignmentResult<? extends ResidentGroup> residents) {
    out.println("PODSUMOWANIE IMPORTU");
    printf(
        ROW_FORMAT,
        "Dzielnica",
        "Przedszk.",
        "Żłobki",
        "Kluby",
        "Miejsca (ż+k)",
        "Parki",
        "Parki [ha]",
        "Dzieci 0-2",
        "Dzieci 3-6");
    List<Row> rows = new ArrayList<>();
    for (District district : kindergartens.assigned().keySet()) {
      Row row =
          new Row(
              district.toString(),
              kindergartens.in(district).size(),
              nurseries.in(district).size(),
              clubs.in(district).size(),
              places(nurseries.in(district)) + places(clubs.in(district)),
              parks.in(district).size(),
              parks.areaHa(district),
              children0to2(residents.in(district)),
              children3to6(residents.in(district)));
      rows.add(row);
      printRow(row);
    }
    Row total = Row.sum(rows);
    printRow(total);

    out.println();
    out.println("Nieprzypisane do żadnej dzielnicy:");
    printUnassigned("przedszkola", kindergartens.unassigned());
    printUnassigned("żłobki", nurseries.unassigned());
    printUnassigned("kluby dziecięce", clubs.unassigned());
    printUnassigned("parki", parks.unassigned());
    printUnassigned("mieszkańcy", residents.unassigned());

    out.println();
    out.println("Kontrola: w dzielnicach + nieprzypisane = zaimportowane");
    printCheck(
        "przedszkola",
        total.kindergartens(),
        kindergartens.unassigned().size(),
        kindergartens.total());
    printCheck("żłobki", total.nurseries(), nurseries.unassigned().size(), nurseries.total());
    printCheck("kluby dziecięce", total.clubs(), clubs.unassigned().size(), clubs.total());
    printCheck(
        "miejsca w żłobkach i klubach",
        total.places(),
        places(records(nurseries.unassigned())) + places(records(clubs.unassigned())),
        places(allRecords(nurseries)) + places(allRecords(clubs)));
    printCheck(
        "parki (różne)",
        (int) parks.assignedParkCount(),
        parks.unassigned().size(),
        (int) parks.total());
    printCheck(
        "dzieci 0-2",
        total.children0to2(),
        children0to2(records(residents.unassigned())),
        children0to2(allRecords(residents)));
    printCheck(
        "dzieci 3-6",
        total.children3to6(),
        children3to6(records(residents.unassigned())),
        children3to6(allRecords(residents)));
    out.flush();
  }

  private void printRow(Row row) {
    printf(
        ROW_FORMAT,
        row.label(),
        row.kindergartens(),
        row.nurseries(),
        row.clubs(),
        row.places(),
        row.parks(),
        String.format(POLISH, "%.2f", row.parkAreaHa()),
        row.children0to2(),
        row.children3to6());
  }

  private void printUnassigned(String dataset, List<? extends Unassigned<?>> unassigned) {
    String byReason =
        unassigned.stream()
            .collect(Collectors.groupingBy(Unassigned::reason, Collectors.counting()))
            .entrySet()
            .stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> entry.getKey().description() + ": " + entry.getValue())
            .collect(Collectors.joining("; "));
    printf(
        "  %s: %d%s%n",
        dataset, unassigned.size(), byReason.isEmpty() ? "" : " (" + byReason + ")");
    unassigned.forEach(entry -> printf("    - %s%n", entry));
  }

  private void printCheck(String label, int inDistricts, int unassigned, int imported) {
    String result = inDistricts + unassigned == imported ? "OK" : "NIEZGODNE";
    printf(
        "  %-30s %d + %d = %d, zaimportowano %d: %s%n",
        label, inDistricts, unassigned, inDistricts + unassigned, imported, result);
  }

  private void printf(String format, Object... args) {
    out.print(String.format(POLISH, format, args));
  }

  private static int places(List<? extends HasPlaces> facilities) {
    return facilities.stream().mapToInt(HasPlaces::places).sum();
  }

  private static int children0to2(List<? extends ResidentGroup> groups) {
    return groups.stream().mapToInt(ResidentGroup::children0to2).sum();
  }

  private static int children3to6(List<? extends ResidentGroup> groups) {
    return groups.stream().mapToInt(ResidentGroup::children3to6).sum();
  }

  /** Wszystkie rekordy wejściowe: przypisane i nieprzypisane. */
  private static <T> List<T> allRecords(AssignmentResult<T> result) {
    List<T> all = new ArrayList<>();
    result.assigned().values().forEach(all::addAll);
    all.addAll(records(result.unassigned()));
    return all;
  }

  private static <T> List<T> records(List<Unassigned<T>> unassigned) {
    return unassigned.stream().map(Unassigned::record).toList();
  }

  /** Liczby jednego wiersza tabeli; ta sama metoda wypisuje dzielnicę i wiersz zbiorczy. */
  private record Row(
      String label,
      int kindergartens,
      int nurseries,
      int clubs,
      int places,
      int parks,
      double parkAreaHa,
      int children0to2,
      int children3to6) {

    static Row sum(List<Row> rows) {
      return new Row(
          "RAZEM w dzielnicach",
          rows.stream().mapToInt(Row::kindergartens).sum(),
          rows.stream().mapToInt(Row::nurseries).sum(),
          rows.stream().mapToInt(Row::clubs).sum(),
          rows.stream().mapToInt(Row::places).sum(),
          rows.stream().mapToInt(Row::parks).sum(),
          rows.stream().mapToDouble(Row::parkAreaHa).sum(),
          rows.stream().mapToInt(Row::children0to2).sum(),
          rows.stream().mapToInt(Row::children3to6).sum());
    }
  }
}
