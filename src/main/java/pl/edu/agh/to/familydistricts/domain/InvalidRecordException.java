package pl.edu.agh.to.familydistricts.domain;

/**
 * Dane nie spełniają reguł modelu domenowego, np. pusta nazwa ulicy albo nieznany typ placówki.
 * Przetwarzanie łapie ten wyjątek, żeby pominąć wiersz źródła; inne wyjątki, np. błędy programisty,
 * przechodzą dalej.
 */
public class InvalidRecordException extends IllegalArgumentException {

  public InvalidRecordException(String message) {
    super(message);
  }
}
