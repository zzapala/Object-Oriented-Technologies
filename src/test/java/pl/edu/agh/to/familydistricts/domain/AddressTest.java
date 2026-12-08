package pl.edu.agh.to.familydistricts.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AddressTest {

  @Test
  void unitIsOptional() {
    Address address = new Address("Grażyny", "18", null, "31-217", "Kraków");

    assertThat(address.unit()).isNull();
  }

  @Test
  void rejectsMissingStreet() {
    assertThatThrownBy(() -> new Address(null, "18", null, "31-217", "Kraków"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("street nie może być puste");
  }

  @Test
  void rejectsBlankBuilding() {
    assertThatThrownBy(() -> new Address("Grażyny", " ", null, "31-217", "Kraków"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("building");
  }

  @ParameterizedTest
  @CsvSource({"30-147, true", "31-999, true", "33-332, false", "32-043, false", "31217, false"})
  void recognisesKrakowPostalCodes(String postalCode, boolean expected) {
    Address address = new Address("Wiedeńska", "108", null, postalCode, "Kraków");

    assertThat(address.hasKrakowPostalCode()).isEqualTo(expected);
  }
}
