package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.JsonNodeFactory;

class DatasetSnapshotTest {

  private static final Instant LATE_EVENING_UTC = Instant.parse("2026-12-07T23:30:00Z");

  @Test
  void versionLabelPrefersSchoolYear() {
    assertThat(snapshot(LocalDate.of(2024, 9, 30), "2024/25").versionLabel())
        .isEqualTo("rok-2024-25");
  }

  @Test
  void versionLabelUsesStateDate() {
    assertThat(snapshot(LocalDate.of(2026, 7, 22), null).versionLabel())
        .isEqualTo("stan-2026-07-22");
  }

  @Test
  void versionLabelFallsBackToFetchDateInWarsaw() {
    assertThat(snapshot(null, null).versionLabel()).isEqualTo("pobrano-2026-12-08");
  }

  private static DatasetSnapshot snapshot(LocalDate stateDate, String schoolYear) {
    return new DatasetSnapshot(
        Dataset.DZIELNICE,
        "https://example.test",
        stateDate,
        schoolYear,
        LATE_EVENING_UTC,
        null,
        "test",
        JsonNodeFactory.instance.arrayNode());
  }
}
