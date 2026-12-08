package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RawDataStoreTest {

  @TempDir Path cacheDirectory;

  private RawDataStore store() {
    return new RawDataStore(new ImportProperties(cacheDirectory, false), TestSupport.MAPPER);
  }

  @Test
  void returnsEmptyWhenNothingWasSaved() {
    assertThat(store().load(Dataset.PARKI)).isEmpty();
  }

  @Test
  void savesSnapshotUnderSourceDirectoryWithVersionInFileNameAndLoadsItBack() {
    DatasetSnapshot snapshot = parks(LocalDate.of(2026, 10, 26));

    Path file = store().save(snapshot);

    assertThat(file).isEqualTo(cacheDirectory.resolve("um/parki__stan-2026-10-26.json"));
    assertThat(store().load(Dataset.PARKI)).contains(snapshot);
  }

  @Test
  void newVersionReplacesOldFile() throws IOException {
    store().save(parks(LocalDate.of(2026, 10, 26)));
    store().save(parks(LocalDate.of(2026, 11, 30)));

    try (Stream<Path> files = Files.list(cacheDirectory.resolve("um"))) {
      assertThat(files.map(f -> f.getFileName().toString()))
          .containsExactly("parki__stan-2026-11-30.json");
    }
  }

  @Test
  void ignoresFilesOfOtherDatasets() {
    store().save(parks(LocalDate.of(2026, 10, 26)));

    assertThat(store().load(Dataset.KLUBY_DZIECIECE)).isEmpty();
  }

  private static DatasetSnapshot parks(LocalDate stateDate) {
    return new DatasetSnapshot(
        Dataset.PARKI,
        "https://api.um.krakow.pl/opendata-srodowisko-parki-miejskie/v1/parki-miejskie-powierzchnia",
        stateDate,
        null,
        TestSupport.NOW,
        1,
        "metadata.number_of_rows = 1",
        TestSupport.MAPPER.readTree(
            """
                        [{"Nazwa":"Bulwary Wisły","Dzielnica":"I, II, VII, VIII, XIII","Powierzchnia_ha":42.05}]"""));
  }
}
