package pl.edu.agh.to.familydistricts.assignment;

import pl.edu.agh.to.familydistricts.domain.District;

/**
 * Granica jednej dzielnicy w EPSG:2180.
 *
 * @param district dzielnica
 * @param boundary wielokąt granicy z MSIP
 */
public record DistrictBoundary(District district, Polygon boundary) {

  public boolean contains(Point point) {
    return boundary.contains(point);
  }
}
