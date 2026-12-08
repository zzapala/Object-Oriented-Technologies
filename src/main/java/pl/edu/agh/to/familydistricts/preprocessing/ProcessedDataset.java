package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.List;

/**
 * Zawartość jednego pliku wynikowego.
 *
 * @param sources surowe zbiory, z których powstały rekordy
 */
public record ProcessedDataset<T>(List<SourceInfo> sources, List<T> records, List<Issue> issues) {

  public ProcessedDataset {
    sources = List.copyOf(sources);
    records = List.copyOf(records);
    issues = List.copyOf(issues);
  }
}
