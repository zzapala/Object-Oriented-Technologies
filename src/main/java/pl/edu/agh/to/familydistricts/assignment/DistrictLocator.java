package pl.edu.agh.to.familydistricts.assignment;

import java.util.List;
import java.util.Optional;
import pl.edu.agh.to.familydistricts.domain.District;

/** Wyszukuje dzielnicę, w której leży punkt (ray casting po granicach dzielnic). */
public final class DistrictLocator {

  private final List<DistrictBoundary> boundaries;

  public DistrictLocator(List<DistrictBoundary> boundaries) {
    this.boundaries = List.copyOf(boundaries);
  }

  /** Pierwsza dzielnica, której granica zawiera punkt; dzielnice nie nachodzą na siebie. */
  public Optional<District> locate(Point point) {
    return boundaries.stream()
        .filter(boundary -> boundary.contains(point))
        .map(DistrictBoundary::district)
        .findFirst();
  }
}
