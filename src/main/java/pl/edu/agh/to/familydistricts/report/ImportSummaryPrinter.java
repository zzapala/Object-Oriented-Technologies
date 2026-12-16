package pl.edu.agh.to.familydistricts.report;

import java.io.PrintStream;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Wypisuje w terminalu podsumowanie importu policzone przez {@link DistrictSummary}: tabelę
 * dzielnic z wierszem zbiorczym, placówki nieprzypisane i kontrolę sum.
 */
public final class ImportSummaryPrinter {

  private static final Locale POLISH = Locale.forLanguageTag("pl");
  private static final String ROW_FORMAT = "%-32s %9s %7s %6s %13s %6s %11s %10s %10s%n";

  private final PrintStream out;

  public ImportSummaryPrinter(PrintStream out) {
    this.out = out;
  }

  public void print(DistrictSummary summary) {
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
    summary.districtRows().forEach(this::printRow);
    printRow(summary.total());

    out.println();
    out.println("Placówki nieprzypisane do żadnej dzielnicy:");
    summary.unassigned().forEach(this::printUnassigned);

    out.println();
    out.println("Kontrola: w dzielnicach + nieprzypisane = zaimportowane");
    summary.checks().forEach(this::printCheck);
    out.flush();
  }

  private void printRow(SummaryRow row) {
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

  private void printUnassigned(UnassignedFacilities unassigned) {
    String byReason =
        unassigned.countByReason().entrySet().stream()
            .map(entry -> entry.getKey().description() + ": " + entry.getValue())
            .collect(Collectors.joining("; "));
    printf(
        "  %s: %d%s%n",
        unassigned.dataset(),
        unassigned.entries().size(),
        byReason.isEmpty() ? "" : " (" + byReason + ")");
    unassigned.entries().forEach(entry -> printf("    - %s%n", entry));
  }

  private void printCheck(SumCheck check) {
    printf(
        "  %-30s %d + %d = %d, zaimportowano %d: %s%n",
        check.label(),
        check.inDistricts(),
        check.unassigned(),
        check.inDistricts() + check.unassigned(),
        check.imported(),
        check.passed() ? "OK" : "NIEZGODNE");
  }

  private void printf(String format, Object... args) {
    out.print(String.format(POLISH, format, args));
  }
}
