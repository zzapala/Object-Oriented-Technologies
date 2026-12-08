package pl.edu.agh.to.familydistricts.assignment;

/**
 * Rekord, którego nie udało się przypisać do dzielnicy.
 *
 * @param record rekord źródłowy
 * @param reason podkategoria
 * @param detail szczegół, np. współrzędne punktu albo oryginalna wartość pola z dzielnicą
 */
public record Unassigned<T>(T record, UnassignedReason reason, String detail) {

  @Override
  public String toString() {
    return "%s: %s [%s]".formatted(reason.description(), detail, record);
  }
}
