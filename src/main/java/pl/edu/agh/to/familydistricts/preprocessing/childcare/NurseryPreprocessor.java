package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.domain.Nursery;
import pl.edu.agh.to.familydistricts.domain.NurseryKind;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.DatasetPreprocessor;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.PolishCollation;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;

/** Łączy trzy tabele żłobków z portalu UMK w jeden plik, z rodzajem żłobka w każdym rekordzie. */
@Component
public class NurseryPreprocessor implements DatasetPreprocessor<Nursery> {

  @Override
  public ProcessedFile output() {
    return ProcessedFile.ZLOBKI;
  }

  @Override
  public List<Dataset> inputs() {
    return List.of(
        Dataset.ZLOBKI_SAMORZADOWE, Dataset.ZLOBKI_PRYWATNE, Dataset.ZLOBKI_NA_ZLECENIE_GMINY);
  }

  @Override
  public ProcessedDataset<Nursery> process(List<DatasetSnapshot> snapshots) {
    Issues issues = new Issues();
    List<Nursery> nurseries = new ArrayList<>();
    for (DatasetSnapshot snapshot : snapshots) {
      NurseryKind kind = kindOf(snapshot.dataset());
      for (PortalFacility facility : PortalFacilityReader.read(snapshot, issues)) {
        nurseries.add(new Nursery(facility.name(), kind, facility.address(), facility.places()));
      }
    }
    nurseries.sort(
        Comparator.comparing(Nursery::name, PolishCollation.ORDER)
            .thenComparing(nursery -> nursery.address().street(), PolishCollation.ORDER)
            .thenComparing(nursery -> nursery.address().building()));
    return new ProcessedDataset<>(
        snapshots.stream().map(SourceInfo::of).toList(),
        nurseries,
        issues.sortedBy(PolishCollation.ORDER));
  }

  static NurseryKind kindOf(Dataset dataset) {
    return switch (dataset) {
      case ZLOBKI_SAMORZADOWE -> NurseryKind.MUNICIPAL;
      case ZLOBKI_PRYWATNE -> NurseryKind.PRIVATE;
      case ZLOBKI_NA_ZLECENIE_GMINY -> NurseryKind.COMMISSIONED_BY_CITY;
      default -> throw new IllegalArgumentException(dataset + " nie jest tabelą żłobków");
    };
  }
}
