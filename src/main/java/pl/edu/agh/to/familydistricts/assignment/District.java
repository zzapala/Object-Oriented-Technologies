package pl.edu.agh.to.familydistricts.assignment;

/**
 * Jedna z 18 dzielnic Krakowa.
 *
 * @param number numer dzielnicy, 1–18
 * @param romanNumber numer rzymski, np. {@code XIV}
 * @param name nazwa, np. {@code Czyżyny}
 * @param boundary granica w EPSG:2180
 */
public record District(int number, String romanNumber, String name, Polygon boundary) {

  public boolean contains(Point point) {
    return boundary.contains(point);
  }

  @Override
  public String toString() {
    return romanNumber + " " + name;
  }
}
