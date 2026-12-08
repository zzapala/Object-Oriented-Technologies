package pl.edu.agh.to.familydistricts.report;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import pl.edu.agh.to.familydistricts.assignment.AssignmentResult;
import pl.edu.agh.to.familydistricts.assignment.Located;
import pl.edu.agh.to.familydistricts.assignment.ParkAssignment;
import pl.edu.agh.to.familydistricts.assignment.ParkShare;
import pl.edu.agh.to.familydistricts.assignment.Unassigned;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.Nursery;

/**
 * Wypisuje w terminalu podsumowanie importu: wiersz dla każdej z 18 dzielnic, wiersz zbiorczy,
 * placówki nieprzypisane i kontrolę, czy przypisane + nieprzypisane = zaimportowane.
 */
public final class ImportSummaryPrinter {

  private static final Locale POLISH = Locale.forLanguageTag("pl");
  private static final String ROW_FORMAT = "%-32s %9s %7s %6s %13s %6s %11s %10s %10s%n";
  private static final int TODDLER_MAX_AGE = 2;
  private static final int PRESCHOOL_MAX_AGE = 6;

  private final PrintStream out;

  public ImportSummaryPrinter(PrintStream out) {
    this.out = out;
  }

  /**
   * @param residents mieszkańcy z jednego dnia stanu, po jednym wpisie na dzielnicę
   */
  public void print(
      AssignmentResult<Located<Kindergarten>> kindergartens,
      AssignmentResult<Located<Nursery>> nurseries,
      AssignmentResult<Located<ChildrenClub>> clubs,
      ParkAssignment parks,
      List<DistrictPopulation> residents) {
    Map<District, List<DistrictPopulation>> residentsByDistrict =
        residents.stream().collect(Collectors.groupingBy(DistrictPopulation::district));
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
    for (District district : District.values()) {
      List<DistrictPopulation> population = residentsByDistrict.getOrDefault(district, List.of());
      Row row =
          new Row(
              district.name() + " " + district.districtName(),
              kindergartens.in(district).size(),
              nurseries.in(district).size(),
              clubs.in(district).size(),
              places(nurseries.in(district), Nursery::places)
                  + places(clubs.in(district), ChildrenClub::places),
              parks.in(district).size(),
              parks.areaHa(district),
              children(population, 0, TODDLER_MAX_AGE),
              children(population, TODDLER_MAX_AGE + 1, PRESCHOOL_MAX_AGE));
      rows.add(row);
      printRow(row);
    }
    Row total = Row.sum(rows);
    printRow(total);

    out.println();
    out.println("Placówki nieprzypisane do żadnej dzielnicy:");
    printUnassigned("przedszkola", kindergartens.unassigned());
    printUnassigned("żłobki", nurseries.unassigned());
    printUnassigned("kluby dziecięce", clubs.unassigned());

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
        places(records(nurseries.unassigned()), Nursery::places)
            + places(records(clubs.unassigned()), ChildrenClub::places),
        places(allRecords(nurseries), Nursery::places)
            + places(allRecords(clubs), ChildrenClub::places));
    printCheck("parki (różne)", distinctParks(parks), 0, parks.parkCount());
    printCheck("dzieci 0-2", total.children0to2(), 0, children(residents, 0, TODDLER_MAX_AGE));
    printCheck(
        "dzieci 3-6",
        total.children3to6(),
        0,
        children(residents, TODDLER_MAX_AGE + 1, PRESCHOOL_MAX_AGE));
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

  private static <T> int places(List<Located<T>> facilities, ToIntFunction<T> places) {
    return facilities.stream().mapToInt(facility -> places.applyAsInt(facility.record())).sum();
  }

  private static int children(List<DistrictPopulation> populations, int minAge, int maxAge) {
    int sum = 0;
    for (DistrictPopulation population : populations) {
      for (int age = minAge; age <= maxAge; age++) {
        sum += population.byAge().getOrDefault(age, 0);
      }
    }
    return sum;
  }

  /** Park leżący w kilku dzielnicach jest w kilku wierszach, ale liczy się raz. */
  private static int distinctParks(ParkAssignment parks) {
    return (int)
        parks.shares().values().stream()
            .flatMap(List::stream)
            .map(ParkShare::park)
            .distinct()
            .count();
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
