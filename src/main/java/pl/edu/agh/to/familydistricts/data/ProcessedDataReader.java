package pl.edu.agh.to.familydistricts.data;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import pl.edu.agh.to.familydistricts.assignment.Located;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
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
    return located(
        records(ProcessedFile.PRZEDSZKOLA, Kindergarten.class),
        Kindergarten::address,
        k -> "RSPO %s %s".formatted(k.rspo(), k.name()));
  }

  public List<Located<Nursery>> nurseries() {
    return located(records(ProcessedFile.ZLOBKI, Nursery.class), Nursery::address, Nursery::name);
  }

  public List<Located<ChildrenClub>> clubs() {
    return located(
        records(ProcessedFile.KLUBY_DZIECIECE, ChildrenClub.class),
        ChildrenClub::address,
        ChildrenClub::name);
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

  private <T> List<Located<T>> located(
      List<T> records, Function<T, Address> address, Function<T, String> name) {
    return records.stream()
        .map(
            r -> {
              Address a = address.apply(r);
              String description =
                  "%s (%s %s, %s)"
                      .formatted(name.apply(r), a.street(), a.building(), a.postalCode());
              return new Located<>(r, description, geocoder.locate(a));
            })
        .toList();
  }

  private <T> List<T> records(ProcessedFile file, Class<T> type) {
    JsonNode records = mapper.readTree(directory.resolve(file.fileName()).toFile()).path("records");
    JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
    return mapper.convertValue(records, listType);
  }
}
