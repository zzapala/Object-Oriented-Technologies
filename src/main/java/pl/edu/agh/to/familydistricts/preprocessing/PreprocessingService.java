package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.importer.RawDataStore;

/**
 * Czyta surowe zbiory z {@code data/raw/}, uruchamia wszystkie {@link DatasetPreprocessor} i
 * zapisuje pliki wynikowe.
 */
@Service
public class PreprocessingService {

  private final RawDataStore store;
  private final ProcessedDataWriter writer;
  private final List<DatasetPreprocessor<?>> preprocessors;

  public PreprocessingService(
      RawDataStore store, ProcessedDataWriter writer, List<DatasetPreprocessor<?>> preprocessors) {
    this.store = store;
    this.writer = writer;
    this.preprocessors =
        preprocessors.stream()
            .sorted(Comparator.comparing(preprocessor -> preprocessor.output()))
            .toList();
  }

  public List<PreprocessingResult> preprocessAll() {
    return preprocessors.stream().map(this::run).toList();
  }

  private PreprocessingResult run(DatasetPreprocessor<?> preprocessor) {
    ProcessedDataset<?> dataset = preprocessor.process(load(preprocessor.inputs()));
    ProcessedFile file = preprocessor.output();
    return new PreprocessingResult(
        file, writer.write(file, dataset), dataset.records().size(), dataset.issues().size());
  }

  private List<DatasetSnapshot> load(List<Dataset> datasets) {
    return datasets.stream()
        .map(
            dataset ->
                store
                    .load(dataset)
                    .orElseThrow(
                        () ->
                            new IllegalStateException(
                                "Brak surowego zbioru " + dataset + "; najpierw uruchom import")))
        .toList();
  }
}
