package pl.edu.agh.to.familydistricts.assignment;

import java.util.List;

/**
 * Wielokąt złożony z jednego lub kilku pierścieni (części albo dziur), tak jak {@code
 * geometry.rings} w odpowiedzi ArcGIS.
 *
 * <p>Przynależność punktu sprawdza algorytm ray casting z regułą parzystości (even-odd): z punktu
 * prowadzimy poziomą półprostą w prawo i liczymy, ile krawędzi ze wszystkich pierścieni przecina.
 * Nieparzysta liczba przecięć oznacza punkt wewnątrz. Liczenie po wszystkich pierścieniach naraz
 * obsługuje zarówno wielokąty wieloczęściowe, jak i dziury.
 */
public final class Polygon {

  private static final int MIN_RING_SIZE = 3;

  private final List<List<Point>> rings;
  private final BoundingBox boundingBox;

  public Polygon(List<List<Point>> rings) {
    if (rings.isEmpty()) {
      throw new IllegalArgumentException("Wielokąt musi mieć co najmniej jeden pierścień");
    }
    for (List<Point> ring : rings) {
      if (ring.size() < MIN_RING_SIZE) {
        throw new IllegalArgumentException(
            "Pierścień musi mieć co najmniej %d punkty, ma %d"
                .formatted(MIN_RING_SIZE, ring.size()));
      }
    }
    this.rings = rings.stream().map(List::copyOf).toList();
    this.boundingBox = boundingBoxOf(this.rings);
  }

  public List<List<Point>> rings() {
    return rings;
  }

  public BoundingBox boundingBox() {
    return boundingBox;
  }

  public boolean contains(Point point) {
    if (!boundingBox.contains(point)) {
      return false;
    }
    boolean inside = false;
    for (List<Point> ring : rings) {
      if (crossingsToTheRight(ring, point) % 2 == 1) {
        inside = !inside;
      }
    }
    return inside;
  }

  /**
   * Liczy krawędzie pierścienia przecinające poziomą półprostą biegnącą z punktu w prawo. Pierścień
   * nie musi powtarzać pierwszego punktu na końcu: krawędź zamykająca jest dodawana zawsze, a
   * zdegenerowana krawędź z punktu do niego samego niczego nie przecina.
   */
  private static int crossingsToTheRight(List<Point> ring, Point point) {
    int crossings = 0;
    Point previous = ring.getLast();
    for (Point current : ring) {
      if (crossesRayToTheRight(previous, current, point)) {
        crossings++;
      }
      previous = current;
    }
    return crossings;
  }

  private static boolean crossesRayToTheRight(Point a, Point b, Point point) {
    // Warunek półotwarty: wierzchołek leżący dokładnie na wysokości punktu liczy się raz.
    boolean spansHeight = (a.y() > point.y()) != (b.y() > point.y());
    if (!spansHeight) {
      return false;
    }
    double crossingX = a.x() + (point.y() - a.y()) * (b.x() - a.x()) / (b.y() - a.y());
    return point.x() < crossingX;
  }

  private static BoundingBox boundingBoxOf(List<List<Point>> rings) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    for (List<Point> ring : rings) {
      for (Point p : ring) {
        minX = Math.min(minX, p.x());
        minY = Math.min(minY, p.y());
        maxX = Math.max(maxX, p.x());
        maxY = Math.max(maxY, p.y());
      }
    }
    return new BoundingBox(minX, minY, maxX, maxY);
  }
}
