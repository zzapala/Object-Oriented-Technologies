package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;

class ImportRunnerTest {

  @Test
  void runsImportOfAllDatasets() {
    ImportService service = mock(ImportService.class);
    when(service.importAll()).thenReturn(List.of());

    new ImportRunner(service).run();

    verify(service).importAll();
  }

  @Test
  void summaryListsEveryDatasetWithSourceOfData() {
    List<ImportResult> results =
        List.of(
            new ImportResult(ImportServiceTest.snapshot(Dataset.PARKI), true),
            new ImportResult(ImportServiceTest.snapshot(Dataset.DZIELNICE), false));

    String summary = ImportSummary.format(results);

    assertThat(summary.lines()).hasSize(3);
    assertThat(summary).contains("PARKI").contains("cache").contains("DZIELNICE").contains("API");
  }
}
