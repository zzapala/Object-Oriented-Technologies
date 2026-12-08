package pl.edu.agh.to.familydistricts.assignment;

import java.util.List;

/** Obszar opisany listą dzielnic zamiast współrzędnych, np. park leżący w kilku dzielnicach. */
public interface MultiDistrictArea {

  /** Numery rzymskie dzielnic, np. {@code ["I", "II", "VII"]}. */
  List<String> districts();

  /** Powierzchnia w hektarach. */
  double areaHa();
}
