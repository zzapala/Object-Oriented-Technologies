package pl.edu.agh.to.familydistricts.preprocessing.childcare;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.InvalidRecordException;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.AddressColumns;
import pl.edu.agh.to.familydistricts.preprocessing.AddressNormalizer;
import pl.edu.agh.to.familydistricts.preprocessing.InvalidRowException;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.RawRow;
import tools.jackson.databind.JsonNode;

/**
 * Czyta tabele żłobków i klubów dziecięcych z portalu UMK, które mają ten sam układ kolumn. Wspólny
 * dla {@link NurseryPreprocessor} i {@link ChildrenClubPreprocessor}.
 */
final class PortalFacilityReader {

  private static final AddressColumns ADDRESS =
      new AddressColumns("Ulica", "Numer budynku", "Numer lokalu", "Kod pocztowy", "Miasto");

  private PortalFacilityReader() {}

  /**
   * Odczytuje placówki z jednej tabeli. Wiersze, których nie da się odczytać, i powtórzenia wierszy
   * z identycznymi danymi są pomijane z uwagą; placówki z kodem pocztowym spoza Krakowa zostają bez
   * zmian, z uwagą.
   */
  static List<PortalFacility> read(DatasetSnapshot snapshot, Issues issues) {
    Set<PortalFacility> facilities = new LinkedHashSet<>();
    int rowNumber = 0;
    for (JsonNode node : snapshot.data()) {
      rowNumber++;
      RawRow row = new RawRow(node);
      try {
        PortalFacility facility = parse(row);
        if (!facilities.add(facility)) {
          issues.add(facility.label(), "powtórzony wiersz z identycznymi danymi; pominięto go");
          continue;
        }
        if (!facility.address().hasKrakowPostalCode()) {
          issues.add(
              facility.label(),
              "kod pocztowy spoza Krakowa: %s; zostawiony bez zmian"
                  .formatted(facility.address().postalCode()));
        }
      } catch (InvalidRowException | InvalidRecordException e) {
        issues.skippedRow(rowLabel(row, snapshot, rowNumber), e.getMessage());
      }
    }
    return List.copyOf(facilities);
  }

  private static PortalFacility parse(RawRow row) {
    Address address = AddressNormalizer.normalize(row, ADDRESS);
    return new PortalFacility(
        AddressNormalizer.clean(row.requiredText("Nazwa")),
        address,
        row.requiredInt("Liczba miejsc"));
  }

  private static String rowLabel(RawRow row, DatasetSnapshot snapshot, int rowNumber) {
    String position = "%s, wiersz %d".formatted(snapshot.dataset().fileSlug(), rowNumber);
    return row.text("Nazwa")
        .map(name -> AddressNormalizer.clean(name) + " (" + position + ")")
        .orElse(position);
  }
}
