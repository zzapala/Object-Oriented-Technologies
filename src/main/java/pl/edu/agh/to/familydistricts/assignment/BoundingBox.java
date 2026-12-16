package pl.edu.agh.to.familydistricts.assignment;

/**
 * Prostokąt ograniczający; pozwala szybko odrzucić dzielnice, w których punkt na pewno nie leży.
 */
public record BoundingBox(double minX, double minY, double maxX, double maxY) {

  public boolean contains(Point point) {
    return point.x() >= minX && point.x() <= maxX && point.y() >= minY && point.y() <= maxY;
  }
}
