package pl.edu.agh.to.familydistricts.importer;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ImportService {

  private final RawDataStore store;
  private final PortalImporter portalImporter;
  private final SioImporter sioImporter;
  private final MsipImporter msipImporter;
  private final boolean refresh;

  public ImportService(
      RawDataStore store,
      PortalImporter portalImporter,
      SioImporter sioImporter,
      MsipImporter msipImporter,
      ImportProperties properties) {
    this.store = store;
    this.portalImporter = portalImporter;
    this.sioImporter = sioImporter;
    this.msipImporter = msipImporter;
    this.refresh = properties.refresh();
  }

  public List<ImportResult> importAll() {
    return Arrays.stream(Dataset.values()).map(this::importDataset).toList();
  }

  public ImportResult importDataset(Dataset dataset) {
    Optional<DatasetSnapshot> cached = refresh ? Optional.empty() : store.load(dataset);
    if (cached.isPresent()) {
      return new ImportResult(cached.get(), true);
    }
    DatasetSnapshot fetched = fetch(dataset);
    store.save(fetched);
    return new ImportResult(fetched, false);
  }

  private DatasetSnapshot fetch(Dataset dataset) {
    return switch (dataset.source()) {
      case PortalTable table -> portalImporter.fetch(dataset, table);
      case SioWorkbook workbook -> sioImporter.fetch(dataset, workbook);
      case MsipLayer layer -> msipImporter.fetch(dataset, layer);
    };
  }
}
