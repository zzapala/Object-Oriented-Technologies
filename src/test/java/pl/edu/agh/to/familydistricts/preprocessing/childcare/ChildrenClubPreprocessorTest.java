package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.edu.agh.to.familydistricts.preprocessing.childcare.PortalRows.row;
import static pl.edu.agh.to.familydistricts.preprocessing.childcare.PortalRows.table;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;

class ChildrenClubPreprocessorTest {

  private final ChildrenClubPreprocessor preprocessor = new ChildrenClubPreprocessor();

  @Test
  void readsClubTable() {
    assertThat(preprocessor.output()).isEqualTo(ProcessedFile.KLUBY_DZIECIECE);
    assertThat(preprocessor.inputs()).containsExactly(Dataset.KLUBY_DZIECIECE);
  }

  @Test
  void mapsRowsToClubsSortedByNameAndAddress() {
    ProcessedDataset<ChildrenClub> result =
        preprocessor.process(
            List.of(
                table(
                    Dataset.KLUBY_DZIECIECE,
                    row("Troskliwe Misie", Map.of("Numer lokalu ", "81")),
                    row("Tup-Tup", Map.of("Ulica", "Barska 69/U6", "Numer budynku", "69")),
                    row("Troskliwe Misie", Map.of("Ulica", "Lea")))));

    assertThat(result.records())
        .containsExactly(
            new ChildrenClub("Troskliwe Misie", address("Lea", "108", null), 15),
            new ChildrenClub("Troskliwe Misie", address("Wiedeńska", "108", "81"), 15),
            new ChildrenClub("Tup-Tup", address("Barska", "69", "U6"), 15));
    assertThat(result.issues()).isEmpty();
  }

  private static Address address(String street, String building, String unit) {
    return new Address(street, building, Optional.ofNullable(unit), "30-147", "Kraków");
  }
}
