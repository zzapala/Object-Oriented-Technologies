package pl.edu.agh.to.familydistricts.assignment;

/** Podkategoria placówki, której nie udało się przypisać do dzielnicy. */
public enum UnassignedReason {
  NO_COORDINATES("brak współrzędnych (adres nie został zgeokodowany)"),
  OUTSIDE_DISTRICTS("punkt poza granicami wszystkich 18 dzielnic");

  private final String description;

  UnassignedReason(String description) {
    this.description = description;
  }

  public String description() {
    return description;
  }
}
