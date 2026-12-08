package pl.edu.agh.to.familydistricts.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Residents;

class ProcessedRecordsTest {

  @Test
  void residentsSumChildrenByAgeAndTreatMissingAgeAsZero() {
    Residents residents =
        new Residents(
            "XVIII", LocalDate.of(2025, 12, 31), Map.of("0", 1, "2", 2, "3", 10, "6", 20, "7", 99));

    assertThat(residents.districtNumber()).isEqualTo(18);
    assertThat(residents.children0to2()).isEqualTo(3);
    assertThat(residents.children3to6()).isEqualTo(30);
    assertThat(residents).hasToString("dzielnica XVIII, stan 2025-12-31");
  }

  @Test
  void residentsWithInvalidDistrictHaveUnknownNumber() {
    assertThat(new Residents("XIXX", LocalDate.of(2025, 12, 31), Map.of()).districtNumber())
        .isEqualTo(-1);
  }
}
