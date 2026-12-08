package pl.edu.agh.to.familydistricts.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ParkTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "Park | PARK",
        "park rzeczny | RIVER_PARK",
        "Park na terenie fortecznym | FORT_PARK",
        "Park ekologiczny | ECOLOGICAL_PARK",
        "Park typu błonia (łąka publiczna) | COMMONS",
        "Łąka | MEADOW",
        "Skwer | SQUARE",
        "Zieleńce | GREEN_AREA"
      })
  void mapsSourceTypeLabels(String label, ParkType expected) {
    assertThat(ParkType.fromSourceLabel(label)).isEqualTo(expected);
  }

  @Test
  void rejectsUnknownType() {
    assertThatThrownBy(() -> ParkType.fromSourceLabel("Las"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Las");
  }

  @Test
  void keepsDistrictsSortedWithoutRepetitions() {
    Park park =
        new Park(
            "Bulwary Wisły",
            ParkKind.CITY_PARK,
            ParkType.PARK,
            List.of(District.VII, District.I, District.VII),
            42.05);

    assertThat(park.districts()).containsExactly(District.I, District.VII);
  }

  @Test
  void rejectsMissingNameDistrictsOrArea() {
    List<District> oldTown = List.of(District.I);

    assertThatThrownBy(() -> new Park(" ", ParkKind.CITY_PARK, ParkType.PARK, oldTown, 1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Park("P", ParkKind.CITY_PARK, ParkType.PARK, List.of(), 1))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("dzielnicy");
    assertThatThrownBy(() -> new Park("P", ParkKind.CITY_PARK, ParkType.PARK, oldTown, 0))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("powierzchnia");
    assertThatThrownBy(() -> new Park("P", ParkKind.CITY_PARK, ParkType.PARK, oldTown, Double.NaN))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Park("P", ParkKind.CITY_PARK, null, oldTown, 1))
        .isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> new Park("P", null, ParkType.PARK, oldTown, 1))
        .isInstanceOf(NullPointerException.class);
  }
}
