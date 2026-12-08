package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedSet;

/**
 * Przypisuje parki do dzielnic na podstawie listy numerów rzymskich.
 *
 * <p>Park leżący w kilku dzielnicach dzieli powierzchnię po równo między nie. Źródło nie podaje
 * geometrii parku, więc nie da się policzyć rzeczywistego podziału, a podział równy zachowuje sumę
 * powierzchni.
 */
public final class ParkAssigner {

  private final DistrictLocator locator;

  public ParkAssigner(DistrictLocator locator) {
    this.locator = locator;
  }

  public <P extends MultiDistrictArea> ParkAssignment<P> assign(List<P> parks) {
    Map<District, List<ParkShare<P>>> shares = AssignmentResult.emptyBuckets(locator.districts());
    List<Unassigned<P>> unassigned = new ArrayList<>();
    for (P park : parks) {
      List<String> numbers = Optional.ofNullable(park.districts()).orElse(List.of());
      Optional<List<District>> districts = toDistricts(numbers);
      if (districts.isEmpty()) {
        unassigned.add(
            new Unassigned<>(park, UnassignedReason.UNKNOWN_DISTRICT, "dzielnice: " + numbers));
        continue;
      }
      List<District> parkDistricts = districts.get();
      double share = park.areaHa() / parkDistricts.size();
      parkDistricts.forEach(
          district -> shares.get(district).add(new ParkShare<>(park, district, share)));
    }
    return new ParkAssignment<>(shares, unassigned);
  }

  /** Dzielnice z listy; puste, gdy lista jest pusta albo któryś numer nie istnieje. */
  private Optional<List<District>> toDistricts(List<String> numbers) {
    SequencedSet<District> districts = new LinkedHashSet<>();
    for (String roman : numbers) {
      Optional<District> district = toDistrict(roman);
      if (district.isEmpty()) {
        return Optional.empty();
      }
      districts.add(district.get());
    }
    return districts.isEmpty() ? Optional.empty() : Optional.of(List.copyOf(districts));
  }

  private Optional<District> toDistrict(String roman) {
    try {
      return locator.byNumber(RomanNumeral.toInt(roman));
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }
}
