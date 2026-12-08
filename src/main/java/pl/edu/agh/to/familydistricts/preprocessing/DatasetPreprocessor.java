package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.List;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;

/**
 * Przetwarzanie surowych zbiorów w jeden plik wynikowy (wzorzec Strategy). Każdy plik ma własną
 * implementację, a {@link PreprocessingService} uruchamia wszystkie po kolei.
 *
 * @param <T> typ rekordu w pliku wynikowym
 */
public interface DatasetPreprocessor<T> {

  /** Plik, który powstaje z przetwarzania. */
  ProcessedFile output();

  /** Surowe zbiory, których potrzebuje {@link #process(List)}, w tej kolejności. */
  List<Dataset> inputs();

  ProcessedDataset<T> process(List<DatasetSnapshot> snapshots);
}
