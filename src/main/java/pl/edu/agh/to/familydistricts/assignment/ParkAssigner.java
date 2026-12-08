package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Przypisuje parki do dzielnic na podstawie pola z numerami rzymskimi. Nazwy dzielnic w tym polu
 * bywają niespójne (np. {@code "Bieżanów - Prokocim"} albo samo {@code "Bieżanów"}), dlatego liczy
 * się tylko numer.
 *
 * <p>Park leżący w kilku dzielnicach dzieli powierzchnię po równo między nie. Źródło nie podaje
 * geometrii parku, więc nie da się policzyć rzeczywistego podziału, a podział równy zachowuje sumę
 * powierzchni.
 */
public final class ParkAssigner {

  /** Numer rzymski na początku pola albo po przecinku, np. {@code "VII Zwierzyniec"}. */
  private static final Pattern DISTRICT_NUMBER =
      Pattern.compile("(?:^|,)\\s*([IVXLCDM]+)(?=\\s|,|$)");

  private final DistrictLocator locator;

  public ParkAssigner(DistrictLocator locator) {
    this.locator = locator;
  }

  public <P extends MultiDistrictArea> ParkAssignment<P> assign(List<P> parks) {
    Map<District, List<ParkShare<P>>> shares = AssignmentResult.emptyBuckets(locator.districts());
    List<Unassigned<P>> unassigned = new ArrayList<>();
    for (P park : parks) {
      String description = Optional.ofNullable(park.districtsDescription()).orElse("");
      Optional<List<District>> districts = parseDistricts(description);
      if (districts.isEmpty()) {
        unassigned.add(
            new Unassigned<>(
                park,
                UnassignedReason.UNKNOWN_DISTRICT,
                "pole dzielnicy: \"" + description + "\""));
        continue;
      }
      List<District> parkDistricts = districts.get();
      double share = park.areaHa() / parkDistricts.size();
      parkDistricts.forEach(
          district -> shares.get(district).add(new ParkShare<>(park, district, share)));
    }
    return new ParkAssignment<>(shares, unassigned);
  }

  /** Dzielnice z pola; puste, gdy nie ma żadnego numeru albo któryś numer nie istnieje. */
  Optional<List<District>> parseDistricts(String description) {
    SequencedSet<District> districts = new LinkedHashSet<>();
    Matcher matcher = DISTRICT_NUMBER.matcher(description);
    while (matcher.find()) {
      Optional<District> district = toDistrict(matcher.group(1));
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
