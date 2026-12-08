package pl.edu.agh.to.familydistricts.assignment;

/** Podkategoria rekordu, którego nie udało się przypisać do dzielnicy. */
public enum UnassignedReason {
  NO_COORDINATES("brak współrzędnych (adres nie został zgeokodowany)"),
  OUTSIDE_DISTRICTS("punkt poza granicami wszystkich 18 dzielnic"),
  UNKNOWN_DISTRICT("nieznany numer lub nazwa dzielnicy w danych źródłowych");

  private final String description;

  UnassignedReason(String description) {
    this.description = description;
  }

  public String description() {
    return description;
  }
}
