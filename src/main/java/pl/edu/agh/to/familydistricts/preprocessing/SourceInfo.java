package pl.edu.agh.to.familydistricts.preprocessing;

import java.time.LocalDate;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;

/**
 * Surowy zbiór, z którego powstał plik wynikowy.
 *
 * @param dataset który zbiór
 * @param sourceUrl adres, z którego pobrano dane
 * @param stateDate data stanu danych; {@code null}, jeśli źródło jej nie podaje
 * @param schoolYear rok szkolny, np. {@code 2024/25}; {@code null} dla zbiorów spoza SIO
 */
public record SourceInfo(
    Dataset dataset, String sourceUrl, LocalDate stateDate, String schoolYear) {

  public static SourceInfo of(DatasetSnapshot snapshot) {
    return new SourceInfo(
        snapshot.dataset(), snapshot.sourceUrl(), snapshot.stateDate(), snapshot.schoolYear());
  }
}
