package pl.edu.agh.to.familydistricts.assignment;

/**
 * Obszar opisany listą dzielnic zamiast współrzędnych, np. park z pola {@code Dzielnica}: {@code
 * "VII Zwierzyniec"} albo {@code "I, II, VII, VIII, XIII"}.
 */
public interface MultiDistrictArea {

  /** Wartość pola z dzielnicami, tak jak w danych źródłowych. */
  String districtsDescription();

  /** Powierzchnia w hektarach. */
  double areaHa();
}
