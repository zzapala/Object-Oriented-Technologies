package pl.edu.agh.to.familydistricts.data;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.assignment.Point;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Address;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class AddressGeocoderTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  private static final JsonNode ENTRIES =
      MAPPER.readTree(
          """
          [
            {"address": {"street": "Wiedeńska", "houseNumber": "108", "postcode": "30-147"},
             "quality": "EXACT", "point": {"x": 1, "y": 1}},
            {"address": {"street": "Barska 69/U6", "houseNumber": "69", "postcode": "30-307"},
             "quality": "EXACT", "point": {"x": 2, "y": 2}},
            {"address": {"street": "Kapelanka 6A/LU 15", "houseNumber": null, "postcode": "30-347"},
             "quality": "EXACT", "point": {"x": 3, "y": 3}},
            {"address": {"street": "Malwowa", "houseNumber": "15 LU 1", "postcode": "30-611"},
             "quality": "EXACT", "point": {"x": 4, "y": 4}},
            {"address": {"street": "Kuźnicy Kołłątajowskiej", "houseNumber": "29 A-B", "postcode": "31-234"},
             "quality": "EXACT", "point": {"x": 5, "y": 5}},
            {"address": {"street": "Fredry", "houseNumber": "6F", "postcode": "31-571"},
             "quality": "NOT_FOUND", "point": null},
            {"address": {"street": "Długa", "houseNumber": "1", "postcode": "31-100"},
             "quality": "EXACT", "point": {"x": 6, "y": 6}},
            {"address": {"street": "Długa", "houseNumber": "1", "postcode": "31-200"},
             "quality": "EXACT", "point": {"x": 7, "y": 7}}
          ]
          """);

  private final AddressGeocoder geocoder = new AddressGeocoder(ENTRIES);

  private static Address address(String street, String building, String postalCode) {
    return new Address(street, building, null, postalCode, "Kraków");
  }

  @Test
  void matchesExactAddressIgnoringCaseAndSpaces() {
    assertThat(geocoder.locate(address("wiedeńska", " 108 ", "30-147"))).contains(new Point(1, 1));
  }

  @Test
  void matchesNumberPastedIntoStreet() {
    assertThat(geocoder.locate(address("Barska", "69", "30-307"))).contains(new Point(2, 2));
    assertThat(geocoder.locate(address("Kapelanka", "6A", "30-347"))).contains(new Point(3, 3));
  }

  @Test
  void ignoresUnitAndSuffixInBuildingNumber() {
    assertThat(geocoder.locate(address("Malwowa", "15", "30-611"))).contains(new Point(4, 4));
    assertThat(geocoder.locate(address("Kuźnicy Kołłątajowskiej", "29A-B", "31-234")))
        .contains(new Point(5, 5));
  }

  @Test
  void fallsBackToStreetAndNumberWhenPostcodeDiffers() {
    assertThat(geocoder.locate(address("Wiedeńska", "108", "30-999"))).contains(new Point(1, 1));
  }

  @Test
  void doesNotGuessWhenStreetAndNumberAreAmbiguous() {
    assertThat(geocoder.locate(address("Długa", "1", "31-300"))).isEmpty();
    assertThat(geocoder.locate(address("Długa", "1", "31-200"))).contains(new Point(7, 7));
  }

  @Test
  void returnsEmptyForNotGeocodedOrUnknownAddress() {
    assertThat(geocoder.locate(address("Fredry", "6F", "31-571"))).isEmpty();
    assertThat(geocoder.locate(address("Nieznana", "1", "30-000"))).isEmpty();
    assertThat(geocoder.locate(address("Barska", null, "30-307"))).isEmpty();
  }
}
