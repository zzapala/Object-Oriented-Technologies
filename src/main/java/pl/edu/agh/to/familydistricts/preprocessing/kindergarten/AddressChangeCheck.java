package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.util.Map;
import java.util.Objects;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;

/**
 * Placówka zmieniła ulicę albo numer budynku między latami szkolnymi. Zmiana lokalu albo kodu
 * pocztowego nie jest zmianą miejsca.
 */
class AddressChangeCheck implements KindergartenCheck {

  @Override
  public void check(KindergartenHistory history, Issues issues) {
    Address previous = null;
    for (Map.Entry<String, KindergartenEntry> year : history.years().entrySet()) {
      Address current = year.getValue().address();
      if (previous != null && !sameBuilding(previous, current)) {
        issues.add(
            history.label(),
            "zmiana adresu w roku szkolnym %s: %s → %s"
                .formatted(year.getKey(), describe(previous), describe(current)));
      }
      previous = current;
    }
  }

  private static boolean sameBuilding(Address first, Address second) {
    return Objects.equals(first.street(), second.street())
        && Objects.equals(first.building(), second.building());
  }

  private static String describe(Address address) {
    return address.street() + " " + address.building();
  }
}
