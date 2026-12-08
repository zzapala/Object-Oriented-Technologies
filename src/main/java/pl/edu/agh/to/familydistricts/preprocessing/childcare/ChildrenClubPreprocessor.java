package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.DatasetPreprocessor;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.PolishCollation;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;

/** Przetwarza tabelę klubów dziecięcych z portalu UMK. */
@Component
public class ChildrenClubPreprocessor implements DatasetPreprocessor<ChildrenClub> {

  @Override
  public ProcessedFile output() {
    return ProcessedFile.KLUBY_DZIECIECE;
  }

  @Override
  public List<Dataset> inputs() {
    return List.of(Dataset.KLUBY_DZIECIECE);
  }

  @Override
  public ProcessedDataset<ChildrenClub> process(List<DatasetSnapshot> snapshots) {
    Issues issues = new Issues();
    List<PortalFacility> facilities = new ArrayList<>();
    for (DatasetSnapshot snapshot : snapshots) {
      facilities.addAll(PortalFacilityReader.read(snapshot, issues));
    }
    List<ChildrenClub> clubs =
        facilities.stream()
            .map(
                facility ->
                    new ChildrenClub(facility.name(), facility.address(), facility.places()))
            .sorted(
                Comparator.comparing(ChildrenClub::name, PolishCollation.ORDER)
                    .thenComparing(club -> club.address().street(), PolishCollation.ORDER)
                    .thenComparing(club -> club.address().building()))
            .toList();
    return new ProcessedDataset<>(
        snapshots.stream().map(SourceInfo::of).toList(),
        clubs,
        issues.sortedBy(PolishCollation.ORDER));
  }
}
