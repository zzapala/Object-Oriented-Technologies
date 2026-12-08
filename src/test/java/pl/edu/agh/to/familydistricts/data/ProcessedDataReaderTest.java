package pl.edu.agh.to.familydistricts.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.ChildcareFacility;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Kindergarten;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Park;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Residents;
import tools.jackson.databind.json.JsonMapper;

/** Na wycinkach plików z {@code data/processed} i pliku geokodowania z zasobów testowych. */
class ProcessedDataReaderTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  private final ProcessedDataReader reader =
      new ProcessedDataReader(
          resource("/data/processed"),
          MAPPER,
          AddressGeocoder.fromFile(resource("/assignment/uug.json").toFile(), MAPPER));

  private static Path resource(String path) {
    try {
      return Path.of(
          Objects.requireNonNull(ProcessedDataReaderTest.class.getResource(path)).toURI());
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }

  @Test
  void readsClubsWithPlacesAndCoordinates() {
    List<ChildcareFacility> clubs = reader.clubs();

    assertThat(clubs).hasSize(3);
    assertThat(clubs).allSatisfy(club -> assertThat(club.location()).isPresent());
    assertThat(clubs.getFirst().places()).isEqualTo(15);
    assertThat(clubs.getFirst().address().street()).isEqualTo("Puszkarska");
  }

  @Test
  void readsNurseriesAndLeavesNotGeocodedWithoutPoint() {
    List<ChildcareFacility> nurseries = reader.nurseries();

    assertThat(nurseries).hasSize(3);
    assertThat(nurseries).extracting(ChildcareFacility::kind).contains("PRIVATE");
    ChildcareFacility notGeocoded =
        nurseries.stream()
            .filter(n -> n.address().street().equals("Osiedle Centrum E"))
            .findFirst()
            .orElseThrow();
    assertThat(notGeocoded.location()).isEmpty();
    assertThat(notGeocoded.toString()).contains("Ence Pence", "Osiedle Centrum E 14, 31-934");
  }

  @Test
  void readsKindergartensAndGeocodesUnusualBuildingNumbers() {
    List<Kindergarten> kindergartens = reader.kindergartens();

    assertThat(kindergartens).hasSize(4);
    assertThat(kindergartens).extracting(Kindergarten::rspo).contains("3786", "26051", "120485");
    assertThat(kindergartens).allSatisfy(k -> assertThat(k.location()).isPresent());
    assertThat(kindergartens.getFirst().toString()).startsWith("RSPO 3786 ");
  }

  @Test
  void readsParksWithDistrictLists() {
    List<Park> parks = reader.parks();

    assertThat(parks).extracting(Park::name).contains("Bulwary Wisły");
    Park bulwary = parks.stream().filter(p -> p.name().equals("Bulwary Wisły")).findFirst().get();
    assertThat(bulwary.districts()).containsExactly("I", "II", "VII", "VIII", "XIII");
    assertThat(bulwary.areaHa()).isEqualTo(42.05);
    assertThat(bulwary).hasToString("Bulwary Wisły");
  }

  @Test
  void readsOnlyLatestResidentsWithChildrenByAgeGroup() {
    List<Residents> residents = reader.latestResidents();

    assertThat(residents).hasSize(2);
    assertThat(residents)
        .allSatisfy(r -> assertThat(r.stateDate()).isEqualTo(LocalDate.of(2025, 12, 31)));
    Residents stareMiasto =
        residents.stream().filter(r -> r.district().equals("I")).findFirst().get();
    assertThat(stareMiasto.districtNumber()).isEqualTo(1);
    int expected0to2 =
        stareMiasto.byAge().get("0") + stareMiasto.byAge().get("1") + stareMiasto.byAge().get("2");
    assertThat(stareMiasto.children0to2()).isEqualTo(expected0to2);
    assertThat(stareMiasto.children3to6()).isPositive();
  }
}
