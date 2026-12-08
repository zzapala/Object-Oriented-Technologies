package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Uwagi zbierane podczas przetwarzania jednego pliku (wzorzec Notification): kolejne kroki dopisują
 * do niego problemy zamiast przerywać przetwarzanie wyjątkiem.
 */
public final class Issues {

  private final List<Issue> collected = new ArrayList<>();

  public void add(String record, String description) {
    collected.add(new Issue(record, description));
  }

  /** Uwaga o wierszu, który pominięto, bo nie dało się go odczytać. */
  public void skippedRow(String record, String reason) {
    add(record, "pominięto wiersz, którego nie da się odczytać: " + reason);
  }

  /**
   * Niezmienna lista uwag posortowana po rekordzie; uwagi do jednego rekordu w kolejności dodania.
   */
  public List<Issue> sortedBy(Comparator<String> recordOrder) {
    return collected.stream().sorted(Comparator.comparing(Issue::record, recordOrder)).toList();
  }
}
