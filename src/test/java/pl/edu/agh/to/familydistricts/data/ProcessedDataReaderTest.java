package pl.edu.agh.to.familydistricts.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.familydistricts.assignment.Located;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.Nursery;
import pl.edu.agh.to.familydistricts.domain.NurseryKind;
import pl.edu.agh.to.familydistricts.domain.Park;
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
    List<Located<ChildrenClub>> clubs = reader.clubs();

    assertThat(clubs).hasSize(3);
    assertThat(clubs).allSatisfy(club -> assertThat(club.location()).isPresent());
    assertThat(clubs.getFirst().record().places()).isEqualTo(15);
    assertThat(clubs.getFirst()).hasToString("\"BIG BEN\" (Puszkarska 7I, 30-644)");
  }

  @Test
  void readsNurseriesAndLeavesNotGeocodedWithoutPoint() {
    List<Located<Nursery>> nurseries = reader.nurseries();

    assertThat(nurseries).hasSize(3);
    assertThat(nurseries).extracting(n -> n.record().kind()).contains(NurseryKind.PRIVATE);
    Located<Nursery> notGeocoded =
        nurseries.stream()
            .filter(n -> n.record().address().street().equals("Osiedle Centrum E"))
            .findFirst()
            .orElseThrow();
    assertThat(notGeocoded.location()).isEmpty();
    assertThat(notGeocoded.toString()).contains("Ence Pence", "Osiedle Centrum E 14, 31-934");
  }

  @Test
  void readsKindergartensAndGeocodesUnusualBuildingNumbers() {
    List<Located<Kindergarten>> kindergartens = reader.kindergartens();

    assertThat(kindergartens).hasSize(4);
    assertThat(kindergartens)
        .extracting(k -> k.record().rspo().toString())
        .contains("3786", "26051", "120485");
    assertThat(kindergartens).allSatisfy(k -> assertThat(k.location()).isPresent());
    assertThat(kindergartens.getFirst().toString()).startsWith("RSPO 3786 ");
    assertThat(kindergartens.getFirst().record().years()).containsKeys("2024/25", "2025/26");
  }

  @Test
  void readsParksWithDistricts() {
    List<Park> parks = reader.parks();

    Park bulwary = parks.stream().filter(p -> p.name().equals("Bulwary Wisły")).findFirst().get();
    assertThat(bulwary.districts())
        .containsExactly(District.I, District.II, District.VII, District.VIII, District.XIII);
    assertThat(bulwary.areaHa()).isEqualTo(42.05);
  }

  @Test
  void readsOnlyLatestResidents() {
    List<DistrictPopulation> residents = reader.latestResidents();

    assertThat(residents)
        .extracting(DistrictPopulation::district)
        .containsExactlyInAnyOrder(District.I, District.XVIII);
    assertThat(residents)
        .allSatisfy(r -> assertThat(r.stateDate()).isEqualTo(LocalDate.of(2025, 12, 31)));
    assertThat(residents.getFirst().byAge()).containsKey(0);
  }
}
