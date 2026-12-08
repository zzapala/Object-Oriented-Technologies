package pl.edu.agh.to.familydistricts.preprocessing;

/**
 * Uwaga do rekordu zauważona przy przetwarzaniu, np. podejrzany kod pocztowy. Rekord z uwagą
 * zostaje w pliku wynikowym, chyba że opis mówi inaczej.
 *
 * @param record czytelny identyfikator rekordu, np. {@code RSPO 6577} albo nazwa placówki
 * @param description opis problemu
 */
public record Issue(String record, String description) {}
