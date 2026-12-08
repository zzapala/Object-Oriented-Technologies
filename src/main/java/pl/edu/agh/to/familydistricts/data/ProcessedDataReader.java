package pl.edu.agh.to.familydistricts.data;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.ChildcareFacility;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Kindergarten;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Park;
import pl.edu.agh.to.familydistricts.data.ProcessedRecords.Residents;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Czyta pliki z preprocessingu ({@code kluby-dzieciece.json}, {@code zlobki.json}, {@code
 * przedszkola.json}, {@code parki.json}, {@code mieszkancy.json}) i dołącza współrzędne placówek.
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

  public List<ChildcareFacility> clubs() {
    return records("kluby-dzieciece.json", ChildcareFacility.class).stream()
        .map(club -> club.withPoint(geocoder.locate(club.address()).orElse(null)))
        .toList();
  }

  public List<ChildcareFacility> nurseries() {
    return records("zlobki.json", ChildcareFacility.class).stream()
        .map(nursery -> nursery.withPoint(geocoder.locate(nursery.address()).orElse(null)))
        .toList();
  }

  public List<Kindergarten> kindergartens() {
    return records("przedszkola.json", Kindergarten.class).stream()
        .map(
            kindergarten ->
                kindergarten.withPoint(geocoder.locate(kindergarten.address()).orElse(null)))
        .toList();
  }

  public List<Park> parks() {
    return records("parki.json", Park.class);
  }

  /** Mieszkańcy z najnowszego stanu w pliku. */
  public List<Residents> latestResidents() {
    List<Residents> all = records("mieszkancy.json", Residents.class);
    Optional<Residents> latest = all.stream().max(Comparator.comparing(Residents::stateDate));
    return latest
        .map(newest -> all.stream().filter(r -> r.stateDate().equals(newest.stateDate())).toList())
        .orElse(List.of());
  }

  private <T> List<T> records(String fileName, Class<T> type) {
    JsonNode records = mapper.readTree(directory.resolve(fileName).toFile()).path("records");
    JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
    return mapper.convertValue(records, listType);
  }
}
