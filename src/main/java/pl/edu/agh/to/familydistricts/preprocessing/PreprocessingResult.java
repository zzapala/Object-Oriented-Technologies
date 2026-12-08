package pl.edu.agh.to.familydistricts.preprocessing;

import java.nio.file.Path;

/**
 * Wynik przetworzenia jednego pliku.
 *
 * @param file który plik
 * @param path gdzie go zapisano
 * @param records liczba rekordów
 * @param issues liczba uwag
 */
public record PreprocessingResult(ProcessedFile file, Path path, int records, int issues) {}
