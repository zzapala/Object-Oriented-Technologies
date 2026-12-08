package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static pl.edu.agh.to.familydistricts.preprocessing.childcare.PortalRows.row;
import static pl.edu.agh.to.familydistricts.preprocessing.childcare.PortalRows.table;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.Nursery;
import pl.edu.agh.to.familydistricts.domain.NurseryKind;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.preprocessing.Issue;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;

class NurseryPreprocessorTest {

  private final NurseryPreprocessor preprocessor = new NurseryPreprocessor();

  @Test
  void readsThreeNurseryTablesIntoOneFile() {
    assertThat(preprocessor.output()).isEqualTo(ProcessedFile.ZLOBKI);
    assertThat(preprocessor.inputs())
        .containsExactly(
            Dataset.ZLOBKI_SAMORZADOWE, Dataset.ZLOBKI_PRYWATNE, Dataset.ZLOBKI_NA_ZLECENIE_GMINY);
  }

  @Test
  void mergesTablesWithKindAndSortsByPolishName() {
    ProcessedDataset<Nursery> result =
        preprocessor.process(
            List.of(
                table(Dataset.ZLOBKI_SAMORZADOWE, row("Żłobek Samorządowy Nr 1")),
                table(Dataset.ZLOBKI_PRYWATNE, row("Zielony Żłobek"), row("Ćma")),
                table(Dataset.ZLOBKI_NA_ZLECENIE_GMINY, row("Misie-Pysie"))));

    assertThat(result.records())
        .extracting(Nursery::name, Nursery::kind)
        .containsExactly(
            tuple("Ćma", NurseryKind.PRIVATE),
            tuple("Misie-Pysie", NurseryKind.COMMISSIONED_BY_CITY),
            tuple("Zielony Żłobek", NurseryKind.PRIVATE),
            tuple("Żłobek Samorządowy Nr 1", NurseryKind.MUNICIPAL));
    assertThat(result.records().stream().mapToInt(Nursery::places).sum()).isEqualTo(60);
    assertThat(result.sources())
        .extracting(SourceInfo::dataset)
        .containsExactly(
            Dataset.ZLOBKI_SAMORZADOWE, Dataset.ZLOBKI_PRYWATNE, Dataset.ZLOBKI_NA_ZLECENIE_GMINY);
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void dropsDuplicatedRowsAndReportsThem() {
    ProcessedDataset<Nursery> result =
        preprocessor.process(
            List.of(table(Dataset.ZLOBKI_PRYWATNE, row("Hutniczek"), row("Hutniczek"))));

    assertThat(result.records()).hasSize(1);
    assertThat(result.issues())
        .containsExactly(
            new Issue(
                "Hutniczek (Wiedeńska 108)",
                "powtórzony wiersz z identycznymi danymi; pominięto go"));
  }

  @Test
  void rejectsTableThatIsNotANurseryTable() {
    assertThatThrownBy(() -> NurseryPreprocessor.kindOf(Dataset.KLUBY_DZIECIECE))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("KLUBY_DZIECIECE");
  }
}
