package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import tools.jackson.databind.json.JsonMapper;

class SourceInfoTest {

  @Test
  void copiesOriginFieldsFromSnapshot() {
    DatasetSnapshot snapshot =
        new DatasetSnapshot(
            Dataset.PRZEDSZKOLA_2024_25,
            "https://example.org/sio.xlsx",
            LocalDate.of(2024, 9, 30),
            "2024/25",
            Instant.parse("2026-12-01T10:00:00Z"),
            null,
            "file_size = 1 B",
            JsonMapper.builder().build().readTree("[]"));

    assertThat(SourceInfo.of(snapshot))
        .isEqualTo(
            new SourceInfo(
                Dataset.PRZEDSZKOLA_2024_25,
                "https://example.org/sio.xlsx",
                LocalDate.of(2024, 9, 30),
                "2024/25"));
  }
}
