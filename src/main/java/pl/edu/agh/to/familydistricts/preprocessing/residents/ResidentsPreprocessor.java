package pl.edu.agh.to.familydistricts.preprocessing.residents;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.DatasetPreprocessor;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.RawRow;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;
import tools.jackson.databind.JsonNode;

/**
 * Sumuje mieszkańców z tabel „zameldowani na pobyt stały” do liczby mieszkańców według dzielnicy,
 * daty stanu i wieku. Wiek to rok stanu minus rok urodzenia, czyli wiek ukończony w dniu stanu (31
 * grudnia). Płeć nie jest potrzebna, więc obie płcie są sumowane.
 */
@Component
public class ResidentsPreprocessor implements DatasetPreprocessor<DistrictPopulation> {

  @Override
  public ProcessedFile output() {
    return ProcessedFile.MIESZKANCY;
  }

  @Override
  public List<Dataset> inputs() {
    return List.of(Dataset.MIESZKANCY_2023, Dataset.MIESZKANCY_2024, Dataset.MIESZKANCY_2025);
  }

  @Override
  public ProcessedDataset<DistrictPopulation> process(List<DatasetSnapshot> snapshots) {
    Issues issues = new Issues();
    List<DistrictPopulation> populations = new ArrayList<>();
    for (DatasetSnapshot snapshot : snapshots) {
      populations.addAll(processSnapshot(snapshot, issues));
    }
    populations.sort(
        Comparator.comparing(DistrictPopulation::stateDate)
            .thenComparing(DistrictPopulation::district));
    return new ProcessedDataset<>(
        snapshots.stream().map(SourceInfo::of).toList(),
        populations,
        issues.sortedBy(Comparator.naturalOrder()));
  }

  private static List<DistrictPopulation> processSnapshot(DatasetSnapshot snapshot, Issues issues) {
    LocalDate stateDate =
        Objects.requireNonNull(
            snapshot.stateDate(), () -> "zbiór " + snapshot.dataset() + " nie ma daty stanu");
    String source = snapshot.dataset().fileSlug();
    Map<District, SortedMap<Integer, Integer>> byDistrict = new EnumMap<>(District.class);
    Map<District, String> mismatchedLabels = new EnumMap<>(District.class);

    int rowNumber = 0;
    for (JsonNode node : snapshot.data()) {
      rowNumber++;
      RawRow row = new RawRow(node);
      try {
        District district = District.fromNumber(row.requiredInt("Nr_Dzielnicy"));
        int age = stateDate.getYear() - row.requiredInt("Rok_Urodzenia");
        int count = row.requiredInt("Liczba_osób");
        if (age < 0) {
          throw new IllegalArgumentException("rok urodzenia późniejszy niż data stanu");
        }
        if (count < 0) {
          throw new IllegalArgumentException("ujemna liczba osób: " + count);
        }
        String label = row.text("Dzielnica");
        if (label != null && !district.matchesLabel(label)) {
          mismatchedLabels.putIfAbsent(district, label);
        }
        byDistrict.computeIfAbsent(district, d -> new TreeMap<>()).merge(age, count, Integer::sum);
      } catch (IllegalArgumentException e) {
        issues.skippedRow("%s, wiersz %d".formatted(source, rowNumber), e.getMessage());
      }
    }

    mismatchedLabels.forEach(
        (district, label) ->
            issues.add(
                source + ", dzielnica " + district,
                "nazwa „%s” nie pasuje do numeru dzielnicy (%s); przyjęto numer"
                    .formatted(label, district.districtName())));
    List<DistrictPopulation> populations = new ArrayList<>();
    for (District district : District.values()) {
      SortedMap<Integer, Integer> ages = byDistrict.get(district);
      if (ages == null) {
        issues.add(source + ", dzielnica " + district, "brak mieszkańców tej dzielnicy w zbiorze");
      } else {
        populations.add(population(district, stateDate, ages));
      }
    }
    return populations;
  }

  private static DistrictPopulation population(
      District district, LocalDate stateDate, SortedMap<Integer, Integer> ages) {
    SortedMap<Integer, Integer> filled = new TreeMap<>();
    for (int age = 0; age <= ages.lastKey(); age++) {
      filled.put(age, ages.getOrDefault(age, 0));
    }
    int total = filled.values().stream().mapToInt(Integer::intValue).sum();
    return new DistrictPopulation(district, stateDate, total, filled);
  }
}
