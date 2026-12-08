package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.Locale;

/** Pliki wynikowe przetwarzania. */
public enum ProcessedFile {
  PRZEDSZKOLA,
  ZLOBKI,
  KLUBY_DZIECIECE,
  MIESZKANCY,
  PARKI;

  /** Nazwa pliku, np. {@code kluby-dzieciece.json}. */
  public String fileName() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-') + ".json";
  }
}
