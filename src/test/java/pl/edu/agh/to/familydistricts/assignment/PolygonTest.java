package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PolygonTest {

  private static List<Point> ring(double... coordinates) {
    List<Point> points = new java.util.ArrayList<>();
    for (int i = 0; i < coordinates.length; i += 2) {
      points.add(new Point(coordinates[i], coordinates[i + 1]));
    }
    return points;
  }

  private static final Polygon SQUARE = new Polygon(List.of(ring(0, 0, 10, 0, 10, 10, 0, 10)));

  /** Litera U: wcięcie od góry między x = 3 a x = 7, od y = 3 w górę. */
  private static final Polygon U_SHAPE =
      new Polygon(List.of(ring(0, 0, 10, 0, 10, 10, 7, 10, 7, 3, 3, 3, 3, 10, 0, 10)));

  private static final Polygon WITH_HOLE =
      new Polygon(List.of(ring(0, 0, 10, 0, 10, 10, 0, 10), ring(4, 4, 6, 4, 6, 6, 4, 6)));

  private static final Polygon TWO_PARTS =
      new Polygon(List.of(ring(0, 0, 2, 0, 2, 2, 0, 2), ring(5, 5, 7, 5, 7, 7, 5, 7)));

  @ParameterizedTest
  @CsvSource({"5, 5, true", "0.1, 9.9, true", "11, 5, false", "-1, 5, false", "5, 10.5, false"})
  void squareContainsInnerPointsOnly(double x, double y, boolean expected) {
    assertThat(SQUARE.contains(new Point(x, y))).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"1, 8, true", "9, 8, true", "5, 1, true", "5, 8, false", "5, 3.5, false"})
  void concaveNotchIsOutside(double x, double y, boolean expected) {
    assertThat(U_SHAPE.contains(new Point(x, y))).isEqualTo(expected);
  }

  @Test
  void rayThroughVertexCountsOnce() {
    // Półprosta z (1, 3) przechodzi przez wierzchołki (3, 3) i (7, 3) litery U.
    assertThat(U_SHAPE.contains(new Point(1, 3))).isTrue();
    // Półprosta z (5, 10) biegnie wzdłuż górnej krawędzi i przez wierzchołki.
    assertThat(U_SHAPE.contains(new Point(5, 10))).isFalse();
  }

  @Test
  void holeIsOutside() {
    assertThat(WITH_HOLE.contains(new Point(5, 5))).isFalse();
    assertThat(WITH_HOLE.contains(new Point(2, 5))).isTrue();
  }

  @Test
  void eachPartOfMultiPolygonIsInside() {
    assertThat(TWO_PARTS.contains(new Point(1, 1))).isTrue();
    assertThat(TWO_PARTS.contains(new Point(6, 6))).isTrue();
    assertThat(TWO_PARTS.contains(new Point(3.5, 3.5))).isFalse();
  }

  @Test
  void closedRingGivesSameResultAsOpenRing() {
    Polygon closed = new Polygon(List.of(ring(0, 0, 10, 0, 10, 10, 0, 10, 0, 0)));
    assertThat(closed.contains(new Point(5, 5))).isTrue();
    assertThat(closed.contains(new Point(15, 5))).isFalse();
  }

  @Test
  void computesBoundingBox() {
    assertThat(TWO_PARTS.boundingBox()).isEqualTo(new BoundingBox(0, 0, 7, 7));
    assertThat(TWO_PARTS.rings()).hasSize(2);
  }

  @Test
  void rejectsInvalidRings() {
    assertThatThrownBy(() -> new Polygon(List.of())).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Polygon(List.of(ring(0, 0, 1, 1))))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
