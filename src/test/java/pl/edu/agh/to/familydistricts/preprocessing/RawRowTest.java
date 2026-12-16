package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class RawRowTest {

  private static final RawRow ROW =
      new RawRow(
          JsonMapper.builder()
              .build()
              .readTree(
                  """
                  {"Liczba miejsc ": 15.0, "Nazwa": "  Klub  ", "Pusta": " ", "Brak": null,
                   "Telefon": 602454775.0, "Ułamek": 1.5, "Tekst": "12"}"""));

  @Test
  void matchesColumnNamesWithoutSurroundingSpaces() {
    assertThat(ROW.requiredInt("Liczba miejsc")).isEqualTo(15);
  }

  @Test
  void readsTextWithoutSurroundingSpaces() {
    assertThat(ROW.text("Nazwa")).contains("Klub");
    assertThat(ROW.text("Pusta")).isEmpty();
    assertThat(ROW.text("Brak")).isEmpty();
    assertThat(ROW.text("Nieznana")).isEmpty();
  }

  @Test
  void readsIntegralNumberAsTextWithoutFraction() {
    assertThat(ROW.text("Telefon")).contains("602454775");
  }

  @Test
  void missingNumberIsZeroOnlyWhenOptional() {
    assertThat(ROW.intOrZero("Brak")).isZero();
    assertThat(ROW.intOrZero("Nieznana")).isZero();
    assertThatThrownBy(() -> ROW.requiredInt("Brak"))
        .isInstanceOf(InvalidRowException.class)
        .hasMessageContaining("Brak");
  }

  @Test
  void rejectsFractionsAndTextAsIntegers() {
    assertThatThrownBy(() -> ROW.intOrZero("Ułamek")).isInstanceOf(InvalidRowException.class);
    assertThatThrownBy(() -> ROW.requiredInt("Tekst")).isInstanceOf(InvalidRowException.class);
  }

  @Test
  void readsFractionalNumbers() {
    assertThat(ROW.requiredDouble("Ułamek")).isEqualTo(1.5);
    assertThat(ROW.requiredDouble("Liczba miejsc")).isEqualTo(15.0);
    assertThatThrownBy(() -> ROW.requiredDouble("Tekst")).isInstanceOf(InvalidRowException.class);
    assertThatThrownBy(() -> ROW.requiredDouble("Brak")).isInstanceOf(InvalidRowException.class);
  }

  @Test
  void requiredTextRejectsBlank() {
    assertThatThrownBy(() -> ROW.requiredText("Pusta"))
        .isInstanceOf(InvalidRowException.class)
        .hasMessageContaining("Pusta");
  }

  @Test
  void listsColumnNamesWithoutSurroundingSpaces() {
    assertThat(ROW.fieldNames()).contains("Liczba miejsc", "Nazwa");
  }
}
