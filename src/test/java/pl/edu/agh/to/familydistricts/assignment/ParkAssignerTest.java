package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ParkAssignerTest {

  private record Park(String name, String districtsDescription, double areaHa)
      implements MultiDistrictArea {}

  private static final Park BLONIA = new Park("Błonia Krakowskie", "VII Zwierzyniec", 41.72);
  private static final Park BULWARY = new Park("Bulwary Wisły", "I, II, VII, VIII, XIII", 42.05);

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

  @ParameterizedTest
  @CsvSource({
    "XII Bieżanów - Prokocim, 12",
    "XII Bieżanów, 12",
    "IX Łagiewniki - Borek Fałęcki, 9",
    "' XVIII Nowa Huta ', 18",
  })
  void readsDistrictFromRomanNumberIgnoringName(String description, int district) {
    assertThat(assigner.parseDistricts(description))
        .hasValueSatisfying(
            districts ->
                assertThat(districts).extracting(District::number).containsExactly(district));
  }

  @Test
  void ignoresDuplicatedDistrict() {
    assertThat(assigner.parseDistricts("I, I Stare Miasto"))
        .hasValueSatisfying(districts -> assertThat(districts).hasSize(1));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "Zwierzyniec", "XIX Nowa", "I, XX"})
  void reportsParkWithUnknownDistrict(String description) {
    Park park = new Park("park", description, 1.0);

    ParkAssignment<Park> result = assigner.assign(List.of(park, BLONIA));

    assertThat(result.unassigned())
        .singleElement()
        .satisfies(
            u -> {
              assertThat(u.record()).isEqualTo(park);
              assertThat(u.reason()).isEqualTo(UnassignedReason.UNKNOWN_DISTRICT);
              assertThat(u.detail()).contains(description);
            });
    assertThat(result.total()).isEqualTo(2);
  }

  @Test
  void reportsParkWithoutDistrictField() {
    ParkAssignment<Park> result = assigner.assign(List.of(new Park("park", null, 1.0)));

    assertThat(result.unassigned()).hasSize(1);
    assertThat(result.assignedParkCount()).isZero();
  }
}
