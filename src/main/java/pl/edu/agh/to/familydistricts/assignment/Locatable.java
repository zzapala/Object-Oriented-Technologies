package pl.edu.agh.to.familydistricts.assignment;

import java.util.Optional;

/** Rekord z położeniem, np. placówka ze zgeokodowanym adresem. */
public interface Locatable {

  /** Współrzędne w EPSG:2180; puste, gdy adresu nie udało się zgeokodować. */
  Optional<Point> location();
}
