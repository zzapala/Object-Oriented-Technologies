package pl.edu.agh.to.familydistricts.importer;

/** niekompletna odpowiedź, brak oczekiwanych danych albo błąd odczytu */
public class DataImportException extends RuntimeException {

  public DataImportException(String message) {
    super(message);
  }

  public DataImportException(String message, Throwable cause) {
    super(message, cause);
  }
}
