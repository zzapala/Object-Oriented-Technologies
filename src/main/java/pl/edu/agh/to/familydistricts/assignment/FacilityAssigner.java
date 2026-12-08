package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.edu.agh.to.familydistricts.domain.District;

/** Przypisuje placówki do dzielnic na podstawie współrzędnych. */
public final class FacilityAssigner {

  private final DistrictLocator locator;

  public FacilityAssigner(DistrictLocator locator) {
    this.locator = locator;
  }

  public <T> AssignmentResult<Located<T>> assign(List<Located<T>> facilities) {
    Map<District, List<Located<T>>> assigned = AssignmentResult.emptyBuckets();
    List<Unassigned<Located<T>>> unassigned = new ArrayList<>();
    for (Located<T> facility : facilities) {
      Optional<Point> location = facility.location();
      if (location.isEmpty()) {
        unassigned.add(new Unassigned<>(facility, UnassignedReason.NO_COORDINATES, "brak punktu"));
        continue;
      }
      Point point = location.get();
      locator
          .locate(point)
          .ifPresentOrElse(
              district -> assigned.get(district).add(facility),
              () ->
                  unassigned.add(
                      new Unassigned<>(
                          facility, UnassignedReason.OUTSIDE_DISTRICTS, "punkt " + point)));
    }
    return new AssignmentResult<>(assigned, unassigned);
  }
}
