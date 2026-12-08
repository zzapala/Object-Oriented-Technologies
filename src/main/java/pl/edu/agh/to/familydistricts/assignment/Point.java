package pl.edu.agh.to.familydistricts.assignment;

import java.util.Locale;

/**
 * Punkt w układzie PL-1992 (EPSG:2180), w takim porządku osi, w jakim zwracają go MSIP i geokoder
 * UUG: {@code x} rośnie na wschód, {@code y} na północ.
 */
public record Point(double x, double y) {

  @Override
  public String toString() {
    return String.format(Locale.ROOT, "(%.2f, %.2f)", x, y);
  }
}
