package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.importer.ImportProperties;
import pl.edu.agh.to.familydistricts.importer.MissingDatasetException;
import pl.edu.agh.to.familydistricts.importer.RawDataStore;
import tools.jackson.databind.json.JsonMapper;

class PreprocessingServiceTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  @TempDir Path root;

  /** Strategia testowa: każdy wiersz wejścia to jeden rekord, każdy zbiór to jedna uwaga. */
  private record CountingPreprocessor(ProcessedFile output, List<Dataset> inputs)
      implements DatasetPreprocessor<String> {

    @Override
    public ProcessedDataset<String> process(List<DatasetSnapshot> snapshots) {
      List<String> records =
          snapshots.stream().flatMap(s -> s.data().valueStream()).map(Object::toString).toList();
      List<Issue> issues =
          snapshots.stream().map(s -> new Issue(s.dataset().name(), "przeczytano")).toList();
      return new ProcessedDataset<>(
          snapshots.stream().map(SourceInfo::of).toList(), records, issues);
    }
  }

  private RawDataStore store() {
    return new RawDataStore(new ImportProperties(root.resolve("raw"), false), MAPPER);
  }

  private PreprocessingService service(DatasetPreprocessor<?>... preprocessors) {
    return new PreprocessingService(
        store(),
        new ProcessedDataWriter(new PreprocessingProperties(root.resolve("processed")), MAPPER),
        List.of(preprocessors));
  }

  @Test
  void runsEveryPreprocessorInFileOrderOnItsInputs() {
    store().save(snapshot(Dataset.PARKI, "[1, 2]"));
    store().save(snapshot(Dataset.KLUBY_DZIECIECE, "[3]"));

    List<PreprocessingResult> results =
        service(
                new CountingPreprocessor(ProcessedFile.PARKI, List.of(Dataset.PARKI)),
                new CountingPreprocessor(
                    ProcessedFile.KLUBY_DZIECIECE, List.of(Dataset.KLUBY_DZIECIECE, Dataset.PARKI)))
            .preprocessAll();

    assertThat(results)
        .containsExactly(
            new PreprocessingResult(
                ProcessedFile.KLUBY_DZIECIECE,
                root.resolve("processed/kluby-dzieciece.json"),
                3,
                2),
            new PreprocessingResult(
                ProcessedFile.PARKI, root.resolve("processed/parki.json"), 2, 1));
    assertThat(Files.exists(root.resolve("processed/parki.json"))).isTrue();
  }

  @Test
  void failsWhenRawSnapshotIsMissing() {
    PreprocessingService service =
        service(new CountingPreprocessor(ProcessedFile.PARKI, List.of(Dataset.PARKI)));

    assertThatThrownBy(service::preprocessAll)
        .isInstanceOf(MissingDatasetException.class)
        .hasMessageContaining("PARKI");
  }

  @Test
  void runnerFormatsOneLinePerFile() {
    String text =
        PreprocessingRunner.format(
            List.of(
                new PreprocessingResult(
                    ProcessedFile.PRZEDSZKOLA,
                    Path.of("data/processed/przedszkola.json"),
                    509,
                    43)));

    assertThat(text).contains("przedszkola.json", "509 rekordów", "43 uwag");
  }

  private static DatasetSnapshot snapshot(Dataset dataset, String data) {
    return new DatasetSnapshot(
        dataset,
        "https://example.org/" + dataset,
        LocalDate.of(2026, 7, 22),
        null,
        Instant.parse("2026-12-01T10:00:00Z"),
        null,
        "test",
        MAPPER.readTree(data));
  }
}
