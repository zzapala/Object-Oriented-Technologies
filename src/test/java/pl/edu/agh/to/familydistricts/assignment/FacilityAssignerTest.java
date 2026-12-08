package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FacilityAssignerTest {

  private record Facility(String name, Optional<Point> location) implements Locatable {}

  private static final Facility NOWA_HUTA =
      new Facility("Osiedle Centrum A 12", Optional.of(new Point(574445.46, 245441.22)));
  private static final Facility MISTRZEJOWICE =
      new Facility("Osiedle Mistrzejowice 9", Optional.of(new Point(573021.74, 248226.76)));
  private static final Facility NOT_GEOCODED = new Facility("bez adresu", Optional.empty());
  private static final Facility OUTSIDE =
      new Facility("poza Krakowem", Optional.of(new Point(500_000, 200_000)));

  private final FacilityAssigner assigner = new FacilityAssigner(TestDistricts.locator());

  @Test
  void assignsFacilitiesToDistrictsByCoordinates() {
    AssignmentResult<Facility> result = assigner.assign(List.of(NOWA_HUTA, MISTRZEJOWICE));

    assertThat(result.in(TestDistricts.district(18))).containsExactly(NOWA_HUTA);
    assertThat(result.in(TestDistricts.district(15))).containsExactly(MISTRZEJOWICE);
    assertThat(result.in(TestDistricts.district(1))).isEmpty();
    assertThat(result.assigned()).hasSize(18);
    assertThat(result.unassigned()).isEmpty();
  }

  @Test
  void reportsUnassignedFacilitiesWithReason() {
    AssignmentResult<Facility> result = assigner.assign(List.of(NOWA_HUTA, NOT_GEOCODED, OUTSIDE));

    assertThat(result.unassignedByReason())
        .containsOnlyKeys(UnassignedReason.NO_COORDINATES, UnassignedReason.OUTSIDE_DISTRICTS);
    assertThat(result.unassignedByReason().get(UnassignedReason.NO_COORDINATES))
        .extracting(Unassigned::record)
        .containsExactly(NOT_GEOCODED);
    Unassigned<Facility> outside =
        result.unassignedByReason().get(UnassignedReason.OUTSIDE_DISTRICTS).getFirst();
    assertThat(outside.record()).isEqualTo(OUTSIDE);
    assertThat(outside.detail()).contains("500000.00", "200000.00");
    assertThat(outside.toString()).contains(UnassignedReason.OUTSIDE_DISTRICTS.description());
  }

  @Test
  void assignedAndUnassignedAddUpToInput() {
    List<Facility> input = List.of(NOWA_HUTA, MISTRZEJOWICE, NOT_GEOCODED, OUTSIDE);

    AssignmentResult<Facility> result = assigner.assign(input);

    assertThat(result.assignedCount()).isEqualTo(2);
    assertThat(result.total()).isEqualTo(input.size());
  }
}
