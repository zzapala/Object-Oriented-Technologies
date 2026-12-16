package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.Nursery;
import pl.edu.agh.to.familydistricts.domain.NurseryKind;

class FacilityAssignerTest {

  private static final Located<Nursery> NOWA_HUTA =
      Located.at(nursery("Ż1", "Osiedle Centrum A", "12"), new Point(574445.46, 245441.22));
  private static final Located<Nursery> MISTRZEJOWICE =
      Located.at(nursery("Ż2", "Osiedle Mistrzejowice", "9"), new Point(573021.74, 248226.76));
  private static final Located<Nursery> NOT_GEOCODED =
      Located.notGeocoded(nursery("Ż3", "Nieznana", "1"));
  private static final Located<Nursery> OUTSIDE =
      Located.at(nursery("Ż4", "Poza Krakowem", "1"), new Point(500_000, 200_000));

  private final FacilityAssigner assigner = new FacilityAssigner(TestDistricts.locator());

  private static Nursery nursery(String name, String street, String building) {
    return new Nursery(
        name, NurseryKind.PRIVATE, new Address(street, building, "31-000", "Kraków"), 10);
  }

  @Test
  void assignsFacilitiesToDistrictsByCoordinates() {
    AssignmentResult<Located<Nursery>> result = assigner.assign(List.of(NOWA_HUTA, MISTRZEJOWICE));

    assertThat(result.in(District.XVIII)).containsExactly(NOWA_HUTA);
    assertThat(result.in(District.XV)).containsExactly(MISTRZEJOWICE);
    assertThat(result.in(District.I)).isEmpty();
    assertThat(result.assigned()).hasSize(18);
    assertThat(result.unassigned()).isEmpty();
  }

  @Test
  void reportsUnassignedFacilitiesWithReason() {
    AssignmentResult<Located<Nursery>> result =
        assigner.assign(List.of(NOWA_HUTA, NOT_GEOCODED, OUTSIDE));

    assertThat(result.unassignedByReason())
        .containsOnlyKeys(UnassignedReason.NO_COORDINATES, UnassignedReason.OUTSIDE_DISTRICTS);
    assertThat(result.unassignedByReason().get(UnassignedReason.NO_COORDINATES))
        .extracting(Unassigned::record)
        .containsExactly(NOT_GEOCODED);
    Unassigned<Located<Nursery>> outside =
        result.unassignedByReason().get(UnassignedReason.OUTSIDE_DISTRICTS).getFirst();
    assertThat(outside.record()).isEqualTo(OUTSIDE);
    assertThat(outside.detail()).contains("500000.00", "200000.00");
    assertThat(outside.toString())
        .contains(UnassignedReason.OUTSIDE_DISTRICTS.description(), "Ż4 (Poza Krakowem 1, 31-000)");
  }

  @Test
  void assignedAndUnassignedAddUpToInput() {
    List<Located<Nursery>> input = List.of(NOWA_HUTA, MISTRZEJOWICE, NOT_GEOCODED, OUTSIDE);

    AssignmentResult<Located<Nursery>> result = assigner.assign(input);

    assertThat(result.assignedCount()).isEqualTo(2);
    assertThat(result.total()).isEqualTo(input.size());
  }

  @Test
  void locatedComparesRecordAndPoint() {
    assertThat(Located.at(NOWA_HUTA.record(), new Point(574445.46, 245441.22)))
        .isEqualTo(NOWA_HUTA)
        .hasSameHashCodeAs(NOWA_HUTA)
        .isNotEqualTo(Located.notGeocoded(NOWA_HUTA.record()));
  }
}
