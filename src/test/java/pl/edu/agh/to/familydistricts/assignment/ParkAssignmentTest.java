package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.Park;
import pl.edu.agh.to.familydistricts.domain.ParkType;

class ParkAssignmentTest {

  private static final Park BLONIA =
      new Park("Błonia Krakowskie", ParkType.COMMONS, List.of(District.VII), 41.72);
  private static final Park BULWARY =
      new Park(
          "Bulwary Wisły",
          ParkType.PARK,
          List.of(District.I, District.II, District.VII, District.VIII, District.XIII),
          42.05);

  @Test
  void assignsSingleDistrictParkWithWholeArea() {
    ParkAssignment result = ParkAssignment.of(List.of(BLONIA));

    assertThat(result.in(District.VII))
        .singleElement()
        .satisfies(share -> assertThat(share.areaHa()).isEqualTo(41.72));
    assertThat(result.parkCount()).isEqualTo(1);
  }

  @Test
  void splitsMultiDistrictParkEqually() {
    ParkAssignment result = ParkAssignment.of(List.of(BULWARY, BLONIA));

    for (District district : List.of(District.I, District.II, District.VIII, District.XIII)) {
      assertThat(result.areaHa(district)).isCloseTo(8.41, within(1e-9));
    }
    assertThat(result.areaHa(District.VII)).isCloseTo(8.41 + 41.72, within(1e-9));
    assertThat(result.in(District.VII)).hasSize(2);
    assertThat(result.areaHa(District.III)).isZero();
    assertThat(result.shares()).hasSize(18);
    assertThat(result.parkCount()).isEqualTo(2);
  }
}
