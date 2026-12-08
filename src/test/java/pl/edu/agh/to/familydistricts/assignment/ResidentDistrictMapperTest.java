package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ResidentDistrictMapperTest {

  private record Residents(int districtNumber, int count) implements DistrictNumbered {}

  private final ResidentDistrictMapper mapper = new ResidentDistrictMapper(TestDistricts.locator());

  @Test
  void mapsDistrictNumbersAndReportsUnknownOnes() {
    Residents stareMiasto = new Residents(1, 10);
    Residents nowaHuta = new Residents(18, 20);
    Residents unknown = new Residents(19, 5);

    AssignmentResult<Residents> result = mapper.assign(List.of(stareMiasto, nowaHuta, unknown));

    assertThat(result.in(TestDistricts.district(1))).containsExactly(stareMiasto);
    assertThat(result.in(TestDistricts.district(18))).containsExactly(nowaHuta);
    assertThat(result.unassigned())
        .singleElement()
        .satisfies(
            u -> {
              assertThat(u.reason()).isEqualTo(UnassignedReason.UNKNOWN_DISTRICT);
              assertThat(u.detail()).contains("19");
            });
    assertThat(result.total()).isEqualTo(3);
  }
}
