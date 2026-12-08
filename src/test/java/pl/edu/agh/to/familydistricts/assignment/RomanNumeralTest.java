package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RomanNumeralTest {

  @ParameterizedTest
  @CsvSource({
    "I, 1",
    "II, 2",
    "IV, 4",
    "V, 5",
    "IX, 9",
    "X, 10",
    "XIV, 14",
    "XVIII, 18",
    "xii, 12",
    "' XIII ', 13",
    "MCMXCIV, 1994"
  })
  void parsesRomanNumbers(String roman, int expected) {
    assertThat(RomanNumeral.toInt(roman)).isEqualTo(expected);
  }

  @Test
  void everyDistrictNumberRoundTrips() {
    for (int i = 1; i <= 18; i++) {
      assertThat(RomanNumeral.toInt(RomanNumeral.toRoman(i))).isEqualTo(i);
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "  ", "IIII", "VX", "IC", "ABC", "X1"})
  void rejectsInvalidNumbers(String roman) {
    assertThatThrownBy(() -> RomanNumeral.toInt(roman))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, 4000})
  void rejectsOutOfRangeNumbers(int number) {
    assertThatThrownBy(() -> RomanNumeral.toRoman(number))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
