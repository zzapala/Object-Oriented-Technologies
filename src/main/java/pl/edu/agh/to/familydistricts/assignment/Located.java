package pl.edu.agh.to.familydistricts.assignment;

import java.util.Objects;
import java.util.Optional;
import pl.edu.agh.to.familydistricts.domain.Facility;

/** Placówka z dołączonym położeniem ze zgeokodowanego adresu. */
public final class Located<T extends Facility> {

  private final T record;

  /** Współrzędne w EPSG:2180; {@code null}, gdy adresu nie udało się zgeokodować. */
  private final Point point;

  private Located(T record, Point point) {
    this.record = Objects.requireNonNull(record, "record");
    this.point = point;
  }

  public static <T extends Facility> Located<T> at(T record, Point point) {
    return new Located<>(record, Objects.requireNonNull(point, "point"));
  }

  /** Placówka, której adresu nie udało się zgeokodować. */
  public static <T extends Facility> Located<T> notGeocoded(T record) {
    return new Located<>(record, null);
  }

  public T record() {
    return record;
  }

  /** Współrzędne w EPSG:2180; puste, gdy adresu nie udało się zgeokodować. */
  public Optional<Point> location() {
    return Optional.ofNullable(point);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Located<?> located
        && record.equals(located.record)
        && Objects.equals(point, located.point);
  }

  @Override
  public int hashCode() {
    return Objects.hash(record, point);
  }

  @Override
  public String toString() {
    return record.description();
  }
}
