package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import pl.edu.agh.to.familydistricts.domain.Address;

/**
 * Placówka odczytana z wiersza tabeli żłobków albo klubów dziecięcych z portalu UMK. Dwa wiersze z
 * równymi wartościami wszystkich pól są duplikatami.
 *
 * @param name nazwa
 * @param address adres po normalizacji
 * @param places liczba miejsc
 */
record PortalFacility(String name, Address address, int places) {

  /** Kolejność alfabetyczna według polskich reguł. */
  static final Comparator<String> POLISH_ORDER = Collator.getInstance(Locale.of("pl"))::compare;

  /** Identyfikator w uwagach: nazwa z adresem, bo nazwy się powtarzają. */
  String label() {
    String unit = address.unit() == null ? "" : "/" + address.unit();
    return "%s (%s %s%s)".formatted(name, address.street(), address.building(), unit);
  }
}
