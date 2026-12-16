package pl.edu.agh.to.familydistricts.report;

import java.util.List;

/** Liczby jednego wiersza tabeli podsumowania: dzielnicy albo wiersza zbiorczego. */
public record SummaryRow(
    String label,
    int kindergartens,
    int nurseries,
    int clubs,
    int places,
    int parks,
    double parkAreaHa,
    int children0to2,
    int children3to6) {

  static SummaryRow sum(String label, List<SummaryRow> rows) {
    return new SummaryRow(
        label,
        rows.stream().mapToInt(SummaryRow::kindergartens).sum(),
        rows.stream().mapToInt(SummaryRow::nurseries).sum(),
        rows.stream().mapToInt(SummaryRow::clubs).sum(),
        rows.stream().mapToInt(SummaryRow::places).sum(),
        rows.stream().mapToInt(SummaryRow::parks).sum(),
        rows.stream().mapToDouble(SummaryRow::parkAreaHa).sum(),
        rows.stream().mapToInt(SummaryRow::children0to2).sum(),
        rows.stream().mapToInt(SummaryRow::children3to6).sum());
  }
}
