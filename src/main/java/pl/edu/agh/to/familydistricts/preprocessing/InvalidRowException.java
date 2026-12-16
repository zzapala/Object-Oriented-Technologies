package pl.edu.agh.to.familydistricts.preprocessing;

/**
 * Wiersza surowego zbioru nie da się odczytać, np. brakuje wymaganej kolumny albo liczba jest
 * tekstem. Preprocesory łapią ten wyjątek, żeby pominąć wiersz z uwagą.
 */
public class InvalidRowException extends RuntimeException {

  public InvalidRowException(String message) {
    super(message);
  }

  public static InvalidRowException missingValue(String field) {
    return new InvalidRowException("brak wartości w kolumnie " + field);
  }
}
