package pl.edu.agh.to.familydistricts.data;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import pl.edu.agh.to.familydistricts.assignment.Located;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.domain.Facility;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.Nursery;
import pl.edu.agh.to.familydistricts.domain.Park;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Czyta pliki zapisane przez przetwarzanie ({@code data/processed/}) do rekordów modelu domenowego.
 * Placówki dostają współrzędne z geokodowania, bo pliki mają tylko adres.
 */
public final class ProcessedDataReader {

  private final Path directory;
  private final JsonMapper mapper;
  private final AddressGeocoder geocoder;

  public ProcessedDataReader(Path directory, JsonMapper mapper, AddressGeocoder geocoder) {
    this.directory = directory;
    this.mapper = mapper;
    this.geocoder = geocoder;
  }

  public List<Located<Kindergarten>> kindergartens() {
    return located(records(ProcessedFile.PRZEDSZKOLA, Kindergarten.class));
  }

  public List<Located<Nursery>> nurseries() {
    return located(records(ProcessedFile.ZLOBKI, Nursery.class));
  }

  public List<Located<ChildrenClub>> clubs() {
    return located(records(ProcessedFile.KLUBY_DZIECIECE, ChildrenClub.class));
  }

  public List<Park> parks() {
    return records(ProcessedFile.PARKI, Park.class);
  }

  /** Mieszkańcy z najnowszego dnia stanu w pliku. */
  public List<DistrictPopulation> latestResidents() {
    List<DistrictPopulation> all = records(ProcessedFile.MIESZKANCY, DistrictPopulation.class);
    return all.stream()
        .map(DistrictPopulation::stateDate)
        .max(Comparator.naturalOrder())
        .map(latest -> all.stream().filter(p -> p.stateDate().equals(latest)).toList())
        .orElse(List.of());
  }

  private <T extends Facility> List<Located<T>> located(List<T> facilities) {
    return facilities.stream()
        .map(
            facility ->
                geocoder
                    .locate(facility.address())
                    .map(point -> Located.at(facility, point))
                    .orElseGet(() -> Located.notGeocoded(facility)))
        .toList();
  }

  private <T> List<T> records(ProcessedFile file, Class<T> type) {
    JsonNode records = mapper.readTree(directory.resolve(file.fileName()).toFile()).path("records");
    JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
    return mapper.convertValue(records, listType);
  }
}
