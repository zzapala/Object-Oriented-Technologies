package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StateDateParserTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "Zbiór zawiera listę klubów. Stan na 22 lipca 2026 r.&nbsp; | 2026-07-22",
        "<p>Stan na 30 września 2024.</p> | 2024-09-30",
        "stan na 31.12.2023 | 2023-12-31",
        "Parki miejskie Data aktualizacji: 26.10.2026 Podgląd | 2026-10-26",
        "Stan na 31 grudnia danego roku. Dane: stan na 31.12.2024 | 2024-12-31"
      })
  void findsStateDateInDescription(String text, LocalDate expected) {
    assertThat(StateDateParser.fromDescription(text)).contains(expected);
  }

  @Test
  void ignoresUnknownMonthNameAndReturnsEmptyWithoutDate() {
    assertThat(StateDateParser.fromDescription("Stan na 5 smarca 2024")).isEmpty();
    assertThat(StateDateParser.fromDescription("Opis bez daty")).isEmpty();
  }

  @Test
  void readsDateFromTableName() {
    assertThat(StateDateParser.fromTableName("zameldowani-na-pobyt-staly-31-12-2025"))
        .contains(LocalDate.of(2025, 12, 31));
    assertThat(StateDateParser.fromTableName("kluby-dzieciece")).isEmpty();
  }

  @Test
  void readsSchoolYearFromTitle() {
    assertThat(StateDateParser.schoolYear("Placówki wychowania przedszkolnego (2024/2025)"))
        .contains("2024/25");
    assertThat(StateDateParser.schoolYear("Bez roku")).isEmpty();
  }
}
