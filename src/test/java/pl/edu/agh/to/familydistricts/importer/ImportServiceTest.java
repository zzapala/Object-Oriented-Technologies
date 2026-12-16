package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.JsonNodeFactory;

class ImportServiceTest {

  private final RawDataStore store = mock(RawDataStore.class);
  private final PortalImporter portal = mock(PortalImporter.class);
  private final SioImporter sio = mock(SioImporter.class);
  private final MsipImporter msip = mock(MsipImporter.class);

  private ImportService service(boolean refresh) {
    return new ImportService(
        store, portal, sio, msip, new ImportProperties(Path.of("unused"), refresh));
  }

  @Test
  void usesCachedSnapshotWithoutCallingService() {
    DatasetSnapshot cached = snapshot(Dataset.PARKI);
    when(store.load(Dataset.PARKI)).thenReturn(Optional.of(cached));

    ImportResult result = service(false).importDataset(Dataset.PARKI);

    assertThat(result).isEqualTo(new ImportResult(cached, true));
    verify(portal, never()).fetch(any(), any());
  }

  @Test
  void fetchesFromMatchingImporterAndSavesWhenCacheIsEmpty() {
    DatasetSnapshot parks = snapshot(Dataset.PARKI);
    DatasetSnapshot kindergartens = snapshot(Dataset.PRZEDSZKOLA_2025_26);
    DatasetSnapshot districts = snapshot(Dataset.DZIELNICE);
    when(store.load(any())).thenReturn(Optional.empty());
    when(portal.fetch(eq(Dataset.PARKI), any())).thenReturn(parks);
    when(sio.fetch(eq(Dataset.PRZEDSZKOLA_2025_26), any())).thenReturn(kindergartens);
    when(msip.fetch(eq(Dataset.DZIELNICE), any())).thenReturn(districts);
    ImportService service = service(false);

    assertThat(service.importDataset(Dataset.PARKI)).isEqualTo(new ImportResult(parks, false));
    assertThat(service.importDataset(Dataset.PRZEDSZKOLA_2025_26).snapshot())
        .isEqualTo(kindergartens);
    assertThat(service.importDataset(Dataset.DZIELNICE).snapshot()).isEqualTo(districts);
    verify(store).save(parks);
    verify(store).save(kindergartens);
    verify(store).save(districts);
  }

  @Test
  void refreshIgnoresCache() {
    DatasetSnapshot fresh = snapshot(Dataset.PARKI);
    when(portal.fetch(eq(Dataset.PARKI), any())).thenReturn(fresh);

    ImportResult result = service(true).importDataset(Dataset.PARKI);

    assertThat(result.fromCache()).isFalse();
    verify(store, never()).load(any());
  }

  @Test
  void importAllCoversEveryDataset() {
    when(store.load(any()))
        .thenAnswer(call -> Optional.of(snapshot(call.getArgument(0, Dataset.class))));

    List<ImportResult> results = service(false).importAll();

    assertThat(results).extracting(r -> r.snapshot().dataset()).containsExactly(Dataset.values());
  }

  static DatasetSnapshot snapshot(Dataset dataset) {
    return new DatasetSnapshot(
        dataset,
        "https://example.test",
        null,
        null,
        TestSupport.NOW,
        0,
        "test",
        JsonNodeFactory.instance.arrayNode());
  }
}
