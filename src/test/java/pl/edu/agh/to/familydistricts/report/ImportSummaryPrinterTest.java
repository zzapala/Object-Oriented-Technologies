package pl.edu.agh.to.familydistricts.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.assignment.Located;
import pl.edu.agh.to.familydistricts.assignment.ParkAssignment;
import pl.edu.agh.to.familydistricts.assignment.Point;
import pl.edu.agh.to.familydistricts.assignment.TestDistricts;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;
import pl.edu.agh.to.familydistricts.domain.Nursery;
import pl.edu.agh.to.familydistricts.domain.NurseryKind;
import pl.edu.agh.to.familydistricts.domain.Park;
import pl.edu.agh.to.familydistricts.domain.ParkType;
import pl.edu.agh.to.familydistricts.domain.Publicness;
import pl.edu.agh.to.familydistricts.domain.Rspo;

class ImportSummaryPrinterTest {

  private static final Address ADDRESS = new Address("Testowa", "1", "30-001", "Kraków");
  private static final LocalDate STATE_DATE = LocalDate.of(2025, 12, 31);

  /** Osiedle Centrum A 12, dzielnica XVIII. */
  private static final Point NOWA_HUTA = new Point(574445.46, 245441.22);

  /** Osiedle Mistrzejowice 9, dzielnica XV. */
  private static final Point MISTRZEJOWICE = new Point(573021.74, 248226.76);

  private static final Point OUTSIDE = new Point(500_000, 200_000);

  private static String output;

  private static Kindergarten kindergarten(String rspo) {
    return new Kindergarten(
        Rspo.of(rspo),
        "Przedszkole " + rspo,
        KindergartenType.KINDERGARTEN,
        Publicness.PUBLIC,
        false,
        ADDRESS,
        Map.of("2025/26", new KindergartenYear(100, 4, 90, Map.of(3, 90))));
  }

  private static Located<Nursery> nursery(String name, Point location, int places) {
    return Located.at(new Nursery(name, NurseryKind.PRIVATE, ADDRESS, places), location);
  }

  private static Located<ChildrenClub> club(String name, Point location, int places) {
    return Located.at(new ChildrenClub(name, ADDRESS, places), location);
  }

  private static DistrictPopulation population(District district, Map<Integer, Integer> byAge) {
    int total = byAge.values().stream().mapToInt(Integer::intValue).sum();
    return new DistrictPopulation(district, STATE_DATE, total, byAge);
  }

  @BeforeAll
  static void printSummary() {
    FacilityAssigner facilities = new FacilityAssigner(TestDistricts.locator());
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    new ImportSummaryPrinter(new PrintStream(buffer, true, StandardCharsets.UTF_8))
        .print(
            new DistrictSummary(
                facilities.assign(
                    List.of(
                        Located.at(kindergarten("1"), NOWA_HUTA),
                        Located.at(kindergarten("2"), NOWA_HUTA),
                        Located.notGeocoded(kindergarten("3")))),
                facilities.assign(
                    List.of(
                        nursery("Ż1", NOWA_HUTA, 30),
                        nursery("Ż2", MISTRZEJOWICE, 20),
                        nursery("Ż3", OUTSIDE, 7))),
                facilities.assign(List.of(club("K1", NOWA_HUTA, 15))),
                ParkAssignment.of(
                    List.of(
                        new Park(
                            "Bulwary Wisły",
                            ParkType.PARK,
                            List.of(
                                District.I,
                                District.II,
                                District.VII,
                                District.VIII,
                                District.XIII),
                            42.05),
                        new Park("Park Ratuszowy", ParkType.PARK, List.of(District.XVIII), 3.5))),
                List.of(
                    population(District.XVIII, Map.of(0, 10, 2, 5, 3, 4, 6, 3, 7, 100)),
                    population(District.XV, Map.of(1, 8)))));
    output = buffer.toString(StandardCharsets.UTF_8);
  }

  private static String line(String startsWith) {
    return output
        .lines()
        .filter(l -> l.startsWith(startsWith))
        .findFirst()
        .orElseThrow(() -> new AssertionError("Brak wiersza: " + startsWith + "\n" + output));
  }

  private static List<String> numbers(String label) {
    return List.of(line(label).substring(label.length()).trim().split("\s+"));
  }

  @Test
  void printsHeaderAndRowForEveryDistrict() {
    assertThat(output).startsWith("PODSUMOWANIE IMPORTU");
    assertThat(output).contains("Przedszk.", "Miejsca (ż+k)", "Dzieci 0-2", "Dzieci 3-6");
    for (District district : District.values()) {
      assertThat(line(district.name() + " " + district.districtName())).isNotBlank();
    }
  }

  @Test
  void printsDistrictRow() {
    // przedszkola, żłobki, kluby, miejsca, parki, ha, dzieci 0-2, 3-6
    assertThat(numbers("XVIII Nowa Huta"))
        .containsExactly("2", "1", "1", "45", "1", "3,50", "15", "7");
    assertThat(numbers("I Stare Miasto"))
        .containsExactly("0", "0", "0", "0", "1", "8,41", "0", "0");
  }

  @Test
  void printsTotalRow() {
    assertThat(numbers("RAZEM w dzielnicach"))
        .containsExactly("2", "2", "1", "65", "6", "45,55", "23", "7");
  }

  @Test
  void printsUnassignedWithReasons() {
    assertThat(output)
        .contains("  przedszkola: 1 (brak współrzędnych (adres nie został zgeokodowany): 1)")
        .contains(
            "    - brak współrzędnych (adres nie został zgeokodowany): brak punktu [RSPO 3 Przedszkole 3 (Testowa 1, 30-001)]")
        .contains("  żłobki: 1 (punkt poza granicami wszystkich 18 dzielnic: 1)");
    assertThat(line("  kluby dziecięce:")).isEqualTo("  kluby dziecięce: 0");
  }

  @Test
  void checksSumsAgainstImportedRecords() {
    assertThat(line("  przedszkola    ")).endsWith("2 + 1 = 3, zaimportowano 3: OK");
    assertThat(line("  miejsca w żłobkach i klubach"))
        .endsWith("65 + 7 = 72, zaimportowano 72: OK");
    assertThat(line("  parki (różne)")).endsWith("2 + 0 = 2, zaimportowano 2: OK");
    assertThat(line("  dzieci 3-6")).endsWith("7 + 0 = 7, zaimportowano 7: OK");
    assertThat(output).doesNotContain("NIEZGODNE");
  }
}
