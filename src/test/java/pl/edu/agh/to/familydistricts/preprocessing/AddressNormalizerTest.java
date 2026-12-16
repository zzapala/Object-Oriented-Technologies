package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.edu.agh.to.familydistricts.domain.Address;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class AddressNormalizerTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();
  private static final AddressColumns COLUMNS =
      new AddressColumns("Ulica", "Budynek", "Lokal", "Kod", "Miasto");

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "ul. Grażyny | Grażyny",
        "os. Osiedle Avia | Osiedle Avia",
        "al. Aleja 3 Maja | Aleja 3 Maja",
        "pl. Plac Bohaterów Getta | Plac Bohaterów Getta",
        "os. Kolorowe | Osiedle Kolorowe",
        "Ul. Lea | Lea",
        "Aleja 29 Listopada | Aleja 29 Listopada",
        "Osiedle 2 Pułku Lotniczego | Osiedle 2 Pułku Lotniczego",
        "28 Lipca 1943 | 28 Lipca 1943",
        "ks. Ferdynanda Machaya | ks. Ferdynanda Machaya",
        "'  Aleja   3 Maja ' | Aleja 3 Maja"
      })
  void normalizesStreet(String street, String expected) {
    assertThat(normalize(street, "1", null).street()).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      nullValues = "-",
      value = {
        "18 | 18 | -",
        "14 A | 14A | -",
        "30 c | 30C | -",
        "8a | 8A | -",
        "53ab | 53AB | -",
        "29 A-B | 29A-B | -",
        "3/LU1 | 3 | LU1",
        "50/LU 1-3 | 50 | LU 1-3",
        "42/45 | 42 | 45",
        "15 LU 1 | 15 | LU 1",
        "14 bud. C | 14 bud. C | -"
      })
  void splitsBuildingNumber(String building, String expectedBuilding, String expectedUnit) {
    Address address = normalize("ul. Grażyny", building, null);

    assertThat(address.building()).isEqualTo(expectedBuilding);
    assertThat(address.unit()).isEqualTo(Optional.ofNullable(expectedUnit));
  }

  @Test
  void keepsUnitFromSourceOverUnitInBuildingNumber() {
    Address address = normalize("ul. Grażyny", "3/LU1", "U2");

    assertThat(address.building()).isEqualTo("3");
    assertThat(address.unit()).contains("U2");
  }

  @Test
  void movesEstateSectionLetterFromBuildingToEstateName() {
    Address address = normalize("Osiedle Centrum ", "E14", "LU2");

    assertThat(address.street()).isEqualTo("Osiedle Centrum E");
    assertThat(address.building()).isEqualTo("14");
    assertThat(address.unit()).contains("LU2");
  }

  @Test
  void keepsLetterPrefixedBuildingOutsideEstates() {
    Address address = normalize("Grażyny", "E14", null);

    assertThat(address.street()).isEqualTo("Grażyny");
    assertThat(address.building()).isEqualTo("E14");
  }

  @Test
  void keepsEstateWithPlainBuildingNumber() {
    Address address = normalize("os. Osiedle Centrum A", "12", null);

    assertThat(address.street()).isEqualTo("Osiedle Centrum A");
    assertThat(address.building()).isEqualTo("12");
  }

  @Test
  void blankUnitIsEmpty() {
    assertThat(normalize("Grażyny", "18", "  ").unit()).isEmpty();
  }

  @Test
  void movesNumberFromStreetWhenBuildingIsMissing() {
    Address address = normalize("Kapelanka 6A/LU 15", null, null);

    assertThat(address.street()).isEqualTo("Kapelanka");
    assertThat(address.building()).isEqualTo("6A");
    assertThat(address.unit()).contains("LU 15");
  }

  @Test
  void dropsDuplicatedNumberFromStreet() {
    Address address = normalize("Barska 69/U6", "69", "U6");

    assertThat(address.street()).isEqualTo("Barska");
    assertThat(address.building()).isEqualTo("69");
    assertThat(address.unit()).contains("U6");
  }

  @Test
  void prefersSourceFieldsOverNumberInStreet() {
    Address address = normalize("Seweryna Goszczyńskiego 1/LU4-LU6", "1", "LU4");

    assertThat(address.street()).isEqualTo("Seweryna Goszczyńskiego");
    assertThat(address.unit()).contains("LU4");
  }

  @ParameterizedTest
  @CsvSource({"Kraków-Podgórze, Kraków", "Kraków - Nowa Huta, Kraków", "' Kraków ', Kraków"})
  void dropsFormerDistrictFromCity(String city, String expected) {
    Address address = normalize("Grażyny", "18", null, "31-217", city);

    assertThat(address.city()).isEqualTo(expected);
  }

  @Test
  void trimsPostalCode() {
    Address address = normalize("Grażyny", "18", null, " 31-217 ", "Kraków");

    assertThat(address.postalCode()).isEqualTo("31-217");
  }

  @Test
  void missingStreetRejectsRow() {
    assertThatThrownBy(() -> normalize(" ", "18", null)).isInstanceOf(InvalidRowException.class);
  }

  @Test
  void cleanCollapsesWhitespace() {
    assertThat(AddressNormalizer.clean(" \t ")).isEmpty();
    assertThat(AddressNormalizer.clean(" a  b ")).isEqualTo("a b");
    assertThat(AddressNormalizer.clean("Nr \u00A03 ")).isEqualTo("Nr 3");
  }

  @Test
  void missingBuildingRejectsRow() {
    assertThatThrownBy(() -> normalize("Grażyny", null, null))
        .isInstanceOf(InvalidRowException.class)
        .hasMessageContaining("Budynek");
  }

  private static Address normalize(String street, String building, String unit) {
    return normalize(street, building, unit, "31-217", "Kraków");
  }

  private static Address normalize(
      String street, String building, String unit, String postalCode, String city) {
    ObjectNode row = MAPPER.createObjectNode();
    row.put("Ulica", street);
    row.put("Budynek", building);
    row.put("Lokal", unit);
    row.put("Kod", postalCode);
    row.put("Miasto", city);
    return AddressNormalizer.normalize(new RawRow(row), COLUMNS);
  }
}
