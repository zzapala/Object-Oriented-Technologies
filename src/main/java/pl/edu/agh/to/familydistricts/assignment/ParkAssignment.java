package pl.edu.agh.to.familydistricts.assignment;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Wynik przypisania parków. Park leżący w kilku dzielnicach ma po jednym udziale w każdej z nich.
 *
 * @param shares udziały parków w każdej dzielnicy; każda dzielnica ma wpis, także pusty
 * @param unassigned parki, których nie udało się przypisać
 */
public record ParkAssignment<P extends MultiDistrictArea>(
    Map<District, List<ParkShare<P>>> shares, List<Unassigned<P>> unassigned) {

  public ParkAssignment {
    Map<District, List<ParkShare<P>>> copy = new LinkedHashMap<>();
    shares.forEach((district, list) -> copy.put(district, List.copyOf(list)));
    shares = Collections.unmodifiableMap(copy);
    unassigned = List.copyOf(unassigned);
  }

  public List<ParkShare<P>> in(District district) {
    return shares.getOrDefault(district, List.of());
  }

  /** Powierzchnia parków w dzielnicy, w hektarach. */
  public double areaHa(District district) {
    return in(district).stream().mapToDouble(ParkShare::areaHa).sum();
  }

  /** Łączna powierzchnia przypisana do dzielnic; równa sumie powierzchni przypisanych parków. */
  public double assignedAreaHa() {
    return shares.values().stream().flatMap(List::stream).mapToDouble(ParkShare::areaHa).sum();
  }

  /** Liczba różnych parków przypisanych do co najmniej jednej dzielnicy. */
  public long assignedParkCount() {
    return shares.values().stream().flatMap(List::stream).map(ParkShare::park).distinct().count();
  }

  public long total() {
    return assignedParkCount() + unassigned.size();
  }
}
