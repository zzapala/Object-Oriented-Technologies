package pl.edu.agh.to.familydistricts.assignment;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.Park;

/**
 * Parki przypisane do dzielnic. Park leżący w kilku dzielnicach dzieli powierzchnię po równo między
 * nie: źródło nie podaje geometrii parku, więc nie da się policzyć rzeczywistego podziału, a
 * podział równy zachowuje sumę powierzchni.
 *
 * @param shares udziały parków w każdej dzielnicy; każda z 18 dzielnic ma wpis, także pusty
 * @param parkCount liczba przypisanych parków (park w kilku dzielnicach liczy się raz)
 */
public record ParkAssignment(Map<District, List<ParkShare>> shares, int parkCount) {

  public ParkAssignment {
    Map<District, List<ParkShare>> copy = AssignmentResult.emptyBuckets();
    shares.forEach((district, list) -> copy.put(district, List.copyOf(list)));
    shares = Collections.unmodifiableMap(copy);
  }

  /** Każdy park dostaje po równo w każdej ze swoich dzielnic. */
  public static ParkAssignment of(List<Park> parks) {
    Map<District, List<ParkShare>> shares =
        parks.stream()
            .flatMap(ParkAssignment::equalShares)
            .collect(
                Collectors.groupingBy(
                    ParkShare::district, () -> new EnumMap<>(District.class), Collectors.toList()));
    return new ParkAssignment(shares, parks.size());
  }

  private static Stream<ParkShare> equalShares(Park park) {
    double share = park.areaHa() / park.districts().size();
    return park.districts().stream().map(district -> new ParkShare(park, district, share));
  }

  public List<ParkShare> in(District district) {
    return shares.get(district);
  }

  /** Powierzchnia parków w dzielnicy, w hektarach. */
  public double areaHa(District district) {
    return in(district).stream().mapToDouble(ParkShare::areaHa).sum();
  }
}
