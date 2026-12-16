package pl.edu.agh.to.familydistricts.assignment;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.Facility;

/** Przypisuje placówki do dzielnic na podstawie współrzędnych. */
public final class FacilityAssigner {

  private final DistrictLocator locator;

  public FacilityAssigner(DistrictLocator locator) {
    this.locator = locator;
  }

  public <T extends Facility> AssignmentResult<Located<T>> assign(List<Located<T>> facilities) {
    Map<Boolean, List<Located<T>>> byGeocoding =
        facilities.stream()
            .collect(Collectors.partitioningBy(facility -> facility.location().isPresent()));
    Map<Optional<District>, List<Located<T>>> byDistrict =
        byGeocoding.get(true).stream()
            .collect(Collectors.groupingBy(facility -> locator.locate(facility.location().get())));

    Map<District, List<Located<T>>> assigned = new EnumMap<>(District.class);
    byDistrict.forEach(
        (district, inDistrict) -> district.ifPresent(found -> assigned.put(found, inDistrict)));
    List<Unassigned<Located<T>>> unassigned =
        Stream.concat(
                byGeocoding.get(false).stream()
                    .map(
                        facility ->
                            new Unassigned<>(
                                facility, UnassignedReason.NO_COORDINATES, "brak punktu")),
                byDistrict.getOrDefault(Optional.empty(), List.of()).stream()
                    .map(
                        facility ->
                            new Unassigned<>(
                                facility,
                                UnassignedReason.OUTSIDE_DISTRICTS,
                                "punkt " + facility.location().get())))
            .toList();
    return new AssignmentResult<>(assigned, unassigned);
  }
}
