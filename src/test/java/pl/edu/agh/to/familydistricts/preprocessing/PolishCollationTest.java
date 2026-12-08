package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class PolishCollationTest {

  @Test
  void sortsPolishLettersAfterTheirBaseLetters() {
    assertThat(
            List.of("Żaglowa", "Zielona", "Łąka", "Lea", "Ćma", "Dąb").stream()
                .sorted(PolishCollation.ORDER))
        .containsExactly("Ćma", "Dąb", "Lea", "Łąka", "Zielona", "Żaglowa");
  }
}
