package pl.edu.agh.to.familydistricts.importer;

import java.util.List;
import java.util.Objects;

final class ImportSummary {

  private static final String ROW_FORMAT = "%-26s %-22s %8s %9s  %-7s %s%n";

  private ImportSummary() {}

  static String format(List<ImportResult> results) {
    StringBuilder table = new StringBuilder();
    table.append(
        ROW_FORMAT.formatted("Zbiór", "Wersja", "Wiersze", "Deklar.", "Źródło", "Kontrola"));
    for (ImportResult result : results) {
      DatasetSnapshot snapshot = result.snapshot();
      table.append(
          ROW_FORMAT.formatted(
              snapshot.dataset(),
              snapshot.versionLabel(),
              snapshot.rowCount(),
              Objects.toString(snapshot.declaredRows(), "-"),
              result.fromCache() ? "cache" : "API",
              snapshot.completenessCheck()));
    }
    return table.toString();
  }
}
