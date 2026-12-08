package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ProcessedFileTest {

  @Test
  void fileNamesMatchDatasets() {
    assertThat(Arrays.stream(ProcessedFile.values()).map(ProcessedFile::fileName))
        .containsExactly(
            "przedszkola.json",
            "zlobki.json",
            "kluby-dzieciece.json",
            "mieszkancy.json",
            "parki.json");
  }
}
