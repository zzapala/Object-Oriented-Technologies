package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.edu.agh.to.familydistricts.domain.District;
import tools.jackson.databind.JsonNode;

class DistrictLocatorTest {

  private final DistrictLocator locator = TestDistricts.locator();

  /** Punkty z pliku geokodowania UUG o znanym położeniu. */
  @ParameterizedTest(name = "{0} -> {3}")
  @CsvSource({
    "Osiedle Centrum A 12, 574445.46, 245441.22, XVIII",
    "Osiedle Mistrzejowice 9, 573021.74, 248226.76, XV",
    "Rynek Główny, 566480.0, 244400.0, I",
  })
  void locatesKnownAddresses(String address, double x, double y, District district) {
    assertThat(locator.locate(new Point(x, y))).contains(district);
  }

  @Test
  void pointOutsideKrakowHasNoDistrict() {
    assertThat(locator.locate(new Point(500_000, 200_000))).isEmpty();
  }

  /** Każdy dokładnie zgeokodowany adres leży w dokładnie jednej dzielnicy. */
  @Test
  void everyExactGeocodedAddressLiesInExactlyOneDistrict() {
    List<String> notInExactlyOne = new ArrayList<>();
    int exact = 0;
    for (JsonNode address : TestDistricts.geocodedAddresses()) {
      if (!"EXACT".equals(address.path("quality").asString())) {
        continue;
      }
      exact++;
      Point point = new Point(address.at("/point/x").asDouble(), address.at("/point/y").asDouble());
      long matching = TestDistricts.boundaries().stream().filter(b -> b.contains(point)).count();
      if (matching != 1) {
        notInExactlyOne.add(address.path("address") + " " + point + " w " + matching);
      }
    }
    assertThat(exact).isGreaterThan(900);
    assertThat(notInExactlyOne).isEmpty();
  }
}
