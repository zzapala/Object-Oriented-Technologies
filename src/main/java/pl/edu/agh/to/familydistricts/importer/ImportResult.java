package pl.edu.agh.to.familydistricts.importer;

/**
 * @param snapshot zaimportowane dane
 * @param fromCache {@code true}, jeśli dane wczytano z lokalnego pliku zamiast z usługi
 */
public record ImportResult(DatasetSnapshot snapshot, boolean fromCache) {}
