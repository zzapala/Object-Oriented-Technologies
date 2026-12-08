package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.District;

class FacilityAssignerTest {

  private static final Located<String> NOWA_HUTA =
      new Located<>("Ż1", "Osiedle Centrum A 12", Optional.of(new Point(574445.46, 245441.22)));
  private static final Located<String> MISTRZEJOWICE =
      new Located<>("Ż2", "Osiedle Mistrzejowice 9", Optional.of(new Point(573021.74, 248226.76)));
  private static final Located<String> NOT_GEOCODED =
      new Located<>("Ż3", "bez współrzędnych", Optional.empty());
  private static final Located<String> OUTSIDE =
      new Located<>("Ż4", "poza Krakowem", Optional.of(new Point(500_000, 200_000)));

  private final FacilityAssigner assigner = new FacilityAssigner(TestDistricts.locator());

  @Test
  void assignsFacilitiesToDistrictsByCoordinates() {
    AssignmentResult<Located<String>> result = assigner.assign(List.of(NOWA_HUTA, MISTRZEJOWICE));

    assertThat(result.in(District.XVIII)).containsExactly(NOWA_HUTA);
    assertThat(result.in(District.XV)).containsExactly(MISTRZEJOWICE);
    assertThat(result.in(District.I)).isEmpty();
    assertThat(result.assigned()).hasSize(18);
    assertThat(result.unassigned()).isEmpty();
  }

  @Test
  void reportsUnassignedFacilitiesWithReason() {
    AssignmentResult<Located<String>> result =
        assigner.assign(List.of(NOWA_HUTA, NOT_GEOCODED, OUTSIDE));

    assertThat(result.unassignedByReason())
        .containsOnlyKeys(UnassignedReason.NO_COORDINATES, UnassignedReason.OUTSIDE_DISTRICTS);
    assertThat(result.unassignedByReason().get(UnassignedReason.NO_COORDINATES))
        .extracting(Unassigned::record)
        .containsExactly(NOT_GEOCODED);
    Unassigned<Located<String>> outside =
        result.unassignedByReason().get(UnassignedReason.OUTSIDE_DISTRICTS).getFirst();
    assertThat(outside.record()).isEqualTo(OUTSIDE);
    assertThat(outside.detail()).contains("500000.00", "200000.00");
    assertThat(outside.toString())
        .contains(UnassignedReason.OUTSIDE_DISTRICTS.description(), "poza Krakowem");
  }

  @Test
  void assignedAndUnassignedAddUpToInput() {
    List<Located<String>> input = List.of(NOWA_HUTA, MISTRZEJOWICE, NOT_GEOCODED, OUTSIDE);

    AssignmentResult<Located<String>> result = assigner.assign(input);

    assertThat(result.assignedCount()).isEqualTo(2);
    assertThat(result.total()).isEqualTo(input.size());
  }
}
