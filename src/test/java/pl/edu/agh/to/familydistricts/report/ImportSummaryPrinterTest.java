package pl.edu.agh.to.familydistricts.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.assignment.DistrictLocator;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.assignment.Locatable;
import pl.edu.agh.to.familydistricts.assignment.MultiDistrictArea;
import pl.edu.agh.to.familydistricts.assignment.ParkAssigner;
import pl.edu.agh.to.familydistricts.assignment.Point;
import pl.edu.agh.to.familydistricts.assignment.ResidentDistrictMapper;
import pl.edu.agh.to.familydistricts.assignment.TestDistricts;

class ImportSummaryPrinterTest {

  private record Kindergarten(String name, Optional<Point> location) implements Locatable {}

  private record Nursery(String name, Optional<Point> location, int places)
      implements Locatable, HasPlaces {}

  private record Park(String name, List<String> districts, double areaHa)
      implements MultiDistrictArea {}

  private record Children(int districtNumber, int children0to2, int children3to6)
      implements ResidentGroup {}

  /** Osiedle Centrum A 12, dzielnica XVIII. */
  private static final Optional<Point> NOWA_HUTA = Optional.of(new Point(574445.46, 245441.22));

  /** Osiedle Mistrzejowice 9, dzielnica XV. */
  private static final Optional<Point> MISTRZEJOWICE = Optional.of(new Point(573021.74, 248226.76));

  private static final Optional<Point> OUTSIDE = Optional.of(new Point(500_000, 200_000));

  private static String output;

  @BeforeAll
  static void printSummary() {
    DistrictLocator locator = TestDistricts.locator();
    FacilityAssigner facilities = new FacilityAssigner(locator);
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    new ImportSummaryPrinter(new PrintStream(buffer, true, StandardCharsets.UTF_8))
        .print(
            facilities.assign(
                List.of(
                    new Kindergarten("P1", NOWA_HUTA),
                    new Kindergarten("P2", NOWA_HUTA),
                    new Kindergarten("P3", Optional.empty()))),
            facilities.assign(
                List.of(
                    new Nursery("Ż1", NOWA_HUTA, 30),
                    new Nursery("Ż2", MISTRZEJOWICE, 20),
                    new Nursery("Ż3", OUTSIDE, 7))),
            facilities.assign(List.of(new Nursery("K1", NOWA_HUTA, 15))),
            new ParkAssigner(locator)
                .assign(
                    List.of(
                        new Park("Bulwary Wisły", List.of("I", "II", "VII", "VIII", "XIII"), 42.05),
                        new Park("Park Ratuszowy", List.of("XVIII"), 3.5),
                        new Park("Bez dzielnicy", List.of("brak"), 1.25))),
            new ResidentDistrictMapper(locator)
                .assign(
                    List.of(
                        new Children(18, 15, 7), new Children(15, 8, 0), new Children(99, 1, 2))));
    output = buffer.toString(StandardCharsets.UTF_8);
  }

  private static String line(String startsWith) {
    return output
        .lines()
        .filter(l -> l.startsWith(startsWith))
        .findFirst()
        .orElseThrow(() -> new AssertionError("Brak wiersza: " + startsWith + "\n" + output));
  }

  private static List<String> numbers(String row, String label) {
    return List.of(row.substring(label.length()).trim().split("\s+"));
  }

  @Test
  void printsHeaderAndRowForEveryDistrict() {
    assertThat(output).startsWith("PODSUMOWANIE IMPORTU");
    assertThat(output).contains("Przedszk.", "Miejsca (ż+k)", "Dzieci 0-2", "Dzieci 3-6");
    TestDistricts.districts().forEach(d -> assertThat(line(d.toString())).isNotBlank());
  }

  @Test
  void printsDistrictRow() {
    // przedszkola, żłobki, kluby, miejsca, parki, ha, dzieci 0-2, 3-6
    assertThat(numbers(line("XVIII Nowa Huta"), "XVIII Nowa Huta"))
        .containsExactly("2", "1", "1", "45", "1", "3,50", "15", "7");
    assertThat(numbers(line("I Stare Miasto"), "I Stare Miasto"))
        .containsExactly("0", "0", "0", "0", "1", "8,41", "0", "0");
  }

  @Test
  void printsTotalRow() {
    assertThat(numbers(line("RAZEM w dzielnicach"), "RAZEM w dzielnicach"))
        .containsExactly("2", "2", "1", "65", "6", "45,55", "23", "7");
  }

  @Test
  void printsUnassignedWithReasons() {
    assertThat(output)
        .contains("  przedszkola: 1 (brak współrzędnych (adres nie został zgeokodowany): 1)")
        .contains("  żłobki: 1 (punkt poza granicami wszystkich 18 dzielnic: 1)")
        .contains("  parki: 1 (nieznany numer lub nazwa dzielnicy w danych źródłowych: 1)")
        .contains("dzielnice: [brak]")
        .contains("  mieszkańcy: 1");
    assertThat(line("  kluby dziecięce:")).isEqualTo("  kluby dziecięce: 0");
  }

  @Test
  void checksSumsAgainstImportedRecords() {
    assertThat(line("  przedszkola    ")).endsWith("2 + 1 = 3, zaimportowano 3: OK");
    assertThat(line("  miejsca w żłobkach i klubach"))
        .endsWith("65 + 7 = 72, zaimportowano 72: OK");
    assertThat(line("  parki (różne)")).endsWith("2 + 1 = 3, zaimportowano 3: OK");
    assertThat(line("  dzieci 3-6")).endsWith("7 + 2 = 9, zaimportowano 9: OK");
    assertThat(output).doesNotContain("NIEZGODNE");
  }
}
