package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ParkAssignerTest {

  private record Park(String name, List<String> districts, double areaHa)
      implements MultiDistrictArea {}

  private static final Park BLONIA = new Park("Błonia Krakowskie", List.of("VII"), 41.72);
  private static final Park BULWARY =
      new Park("Bulwary Wisły", List.of("I", "II", "VII", "VIII", "XIII"), 42.05);

  private final ParkAssigner assigner = new ParkAssigner(TestDistricts.locator());

  @Test
  void assignsSingleDistrictParkWithWholeArea() {
    ParkAssignment<Park> result = assigner.assign(List.of(BLONIA));

    assertThat(result.in(TestDistricts.district(7)))
        .singleElement()
        .satisfies(share -> assertThat(share.areaHa()).isEqualTo(41.72));
    assertThat(result.unassigned()).isEmpty();
  }

  @Test
  void splitsMultiDistrictParkEqually() {
    ParkAssignment<Park> result = assigner.assign(List.of(BULWARY));

    for (int number : new int[] {1, 2, 7, 8, 13}) {
      assertThat(result.areaHa(TestDistricts.district(number))).isCloseTo(8.41, within(1e-9));
    }
    assertThat(result.areaHa(TestDistricts.district(3))).isZero();
    assertThat(result.assignedAreaHa()).isCloseTo(42.05, within(1e-9));
    assertThat(result.assignedParkCount()).isEqualTo(1);
  }

  @Test
  void ignoresDuplicatedDistrict() {
    ParkAssignment<Park> result = assigner.assign(List.of(new Park("p", List.of("I", "I"), 2.0)));

    assertThat(result.in(TestDistricts.district(1)))
        .singleElement()
        .satisfies(share -> assertThat(share.areaHa()).isEqualTo(2.0));
  }

  static Stream<List<String>> unknownDistricts() {
    return Stream.of(List.of(), List.of("XIX"), List.of("I", "XX"), List.of("Zwierzyniec"));
  }

  @ParameterizedTest
  @MethodSource("unknownDistricts")
  void reportsParkWithUnknownDistrict(List<String> districts) {
    Park park = new Park("park", districts, 1.0);

    ParkAssignment<Park> result = assigner.assign(List.of(park, BLONIA));

    assertThat(result.unassigned())
        .singleElement()
        .satisfies(
            u -> {
              assertThat(u.record()).isEqualTo(park);
              assertThat(u.reason()).isEqualTo(UnassignedReason.UNKNOWN_DISTRICT);
              assertThat(u.detail()).contains(districts.toString());
            });
    assertThat(result.total()).isEqualTo(2);
  }

  @Test
  void reportsParkWithoutDistricts() {
    ParkAssignment<Park> result = assigner.assign(List.of(new Park("park", null, 1.0)));

    assertThat(result.unassigned()).hasSize(1);
    assertThat(result.assignedParkCount()).isZero();
  }
}
