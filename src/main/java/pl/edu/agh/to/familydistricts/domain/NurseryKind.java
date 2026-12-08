package pl.edu.agh.to.familydistricts.domain;

/** Rodzaj żłobka według tabeli portalu UMK, z której pochodzi. */
public enum NurseryKind {
  /** Żłobek samorządowy, prowadzony przez gminę. */
  MUNICIPAL,
  /** Żłobek prywatny. */
  PRIVATE,
  /** Żłobek niesamorządowy prowadzony na zlecenie Gminy Miejskiej Kraków. */
  COMMISSIONED_BY_CITY
}
