package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import pl.edu.agh.to.familydistricts.domain.Address;

/**
 * Placówka odczytana z wiersza tabeli żłobków albo klubów dziecięcych z portalu UMK. Dwa wiersze z
 * równymi wartościami wszystkich pól są duplikatami.
 *
 * @param address adres po normalizacji
 */
record PortalFacility(String name, Address address, int places) {

  /** Identyfikator w uwagach: nazwa z adresem, bo nazwy się powtarzają. */
  String label() {
    String unit = address.unit().map(value -> "/" + value).orElse("");
    return "%s (%s %s%s)".formatted(name, address.street(), address.building(), unit);
  }
}
