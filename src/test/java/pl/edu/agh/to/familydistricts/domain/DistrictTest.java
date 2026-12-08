package pl.edu.agh.to.familydistricts.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DistrictTest {

  @Test
  void hasEighteenDistrictsNumberedInOrder() {
    assertThat(District.values()).hasSize(18);
    for (District district : District.values()) {
      assertThat(district.number()).isEqualTo(district.ordinal() + 1);
    }
  }

  @Test
  void findsDistrictByNumberAndRomanNumeral() {
    assertThat(District.fromNumber(9)).isEqualTo(District.IX);
    assertThat(District.fromRoman(" xviii ")).isEqualTo(District.XVIII);
    assertThat(District.XVIII.districtName()).isEqualTo("Nowa Huta");
  }

  @Test
  void rejectsUnknownNumbers() {
    assertThatThrownBy(() -> District.fromNumber(19)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> District.fromRoman("XIX"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "Dzielnica IX Łagiewniki-Borek Fałęcki",
        "IX Łagiewniki - Borek Fałęcki",
        "dzielnica  ix  łagiewniki-borek fałęcki"
      })
  void matchesSourceLabelsOfDistrict(String label) {
    assertThat(District.IX.matchesLabel(label)).isTrue();
  }

  @Test
  void doesNotMatchOtherDistrictOrShortenedName() {
    assertThat(District.IX.matchesLabel("Dzielnica X Swoszowice")).isFalse();
    assertThat(District.XII.matchesLabel("XII Bieżanów")).isFalse();
  }

  @Test
  void populationTotalMustEqualSumByAge() {
    LocalDate date = LocalDate.of(2025, 12, 31);

    assertThat(new DistrictPopulation(District.I, date, 3, Map.of(0, 1, 1, 2)).byAge())
        .containsExactly(Map.entry(0, 1), Map.entry(1, 2));
    assertThatThrownBy(() -> new DistrictPopulation(District.I, date, 4, Map.of(0, 1, 1, 2)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("(3)");
  }
}
