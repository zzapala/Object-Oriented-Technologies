package pl.edu.agh.to.familydistricts;

import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.assignment.District;
import pl.edu.agh.to.familydistricts.assignment.DistrictBoundaryParser;
import pl.edu.agh.to.familydistricts.assignment.DistrictLocator;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.assignment.ParkAssigner;
import pl.edu.agh.to.familydistricts.assignment.ResidentDistrictMapper;
import pl.edu.agh.to.familydistricts.data.AddressGeocoder;
import pl.edu.agh.to.familydistricts.data.ProcessedDataReader;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.RawDataStore;
import pl.edu.agh.to.familydistricts.preprocessing.PreprocessingProperties;
import pl.edu.agh.to.familydistricts.report.ImportSummaryPrinter;
import tools.jackson.databind.json.JsonMapper;

/**
 * Przy starcie aplikacji przypisuje przetworzone dane do dzielnic i wypisuje podsumowanie.
 * Uruchamia się po {@code ImportRunner} ({@code @Order(1)}) i {@code PreprocessingRunner}
 * ({@code @Order(2)}): granice dzielnic bierze z cache importu, a rekordy z plików przetwarzania.
 */
@Component
@Order(3)
@ConditionalOnProperty(
    name = "family-districts.summary.run-on-startup",
    havingValue = "true",
    matchIfMissing = true)
public class SummaryRunner implements CommandLineRunner {

  private static final Path GEOCODING_RESULTS = Path.of("data", "uug.json");

  private final JsonMapper mapper;
  private final RawDataStore rawDataStore;
  private final Path processedDirectory;

  public SummaryRunner(
      JsonMapper mapper, RawDataStore rawDataStore, PreprocessingProperties preprocessing) {
    this.mapper = mapper;
    this.rawDataStore = rawDataStore;
    this.processedDirectory = preprocessing.outputDirectory();
  }

  @Override
  public void run(String... args) {
    DistrictLocator locator = new DistrictLocator(districts());
    AddressGeocoder geocoder = AddressGeocoder.fromFile(GEOCODING_RESULTS.toFile(), mapper);
    ProcessedDataReader data = new ProcessedDataReader(processedDirectory, mapper, geocoder);
    FacilityAssigner facilities = new FacilityAssigner(locator);

    new ImportSummaryPrinter(System.out)
        .print(
            facilities.assign(data.kindergartens()),
            facilities.assign(data.nurseries()),
            facilities.assign(data.clubs()),
            new ParkAssigner(locator).assign(data.parks()),
            new ResidentDistrictMapper(locator).assign(data.latestResidents()));
  }

  private List<District> districts() {
    return rawDataStore
        .load(Dataset.DZIELNICE)
        .map(snapshot -> DistrictBoundaryParser.parse(snapshot.data()))
        .orElseThrow(
            () ->
                new IllegalStateException("Brak granic dzielnic w cache importu (data/raw/msip)"));
  }
}
