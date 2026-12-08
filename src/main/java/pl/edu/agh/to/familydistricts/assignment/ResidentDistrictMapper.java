package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Przypisuje rekordy z gotowym numerem dzielnicy, np. mieszkańców, do obiektów {@link District}.
 */
public final class ResidentDistrictMapper {

  private final DistrictLocator locator;

  public ResidentDistrictMapper(DistrictLocator locator) {
    this.locator = locator;
  }

  public <T extends DistrictNumbered> AssignmentResult<T> assign(List<T> records) {
    Map<District, List<T>> assigned = AssignmentResult.emptyBuckets(locator.districts());
    List<Unassigned<T>> unassigned = new ArrayList<>();
    for (T entry : records) {
      locator
          .byNumber(entry.districtNumber())
          .ifPresentOrElse(
              district -> assigned.get(district).add(entry),
              () ->
                  unassigned.add(
                      new Unassigned<>(
                          entry,
                          UnassignedReason.UNKNOWN_DISTRICT,
                          "numer dzielnicy " + entry.districtNumber())));
    }
    return new AssignmentResult<>(assigned, unassigned);
  }
}
