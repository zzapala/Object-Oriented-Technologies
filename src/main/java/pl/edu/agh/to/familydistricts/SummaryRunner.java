package pl.edu.agh.to.familydistricts;

import java.nio.file.Path;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.assignment.DistrictLocator;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.assignment.ParkAssigner;
import pl.edu.agh.to.familydistricts.assignment.ResidentDistrictMapper;
import pl.edu.agh.to.familydistricts.data.AddressGeocoder;
import pl.edu.agh.to.familydistricts.data.DistrictBoundaryLoader;
import pl.edu.agh.to.familydistricts.data.ProcessedDataReader;
import pl.edu.agh.to.familydistricts.report.ImportSummaryPrinter;
import tools.jackson.databind.json.JsonMapper;

/**
 * Przy starcie aplikacji wczytuje dane z {@code data/}, przypisuje je do dzielnic i wypisuje
 * podsumowanie. Uruchamia się po {@code ImportRunner} ({@code @Order(1)}) i {@code
 * PreprocessingRunner} ({@code @Order(2)}), żeby pliki w {@code data/processed/} już istniały.
 */
@Component
@Order(3)
@ConditionalOnProperty(
    name = "family-districts.summary.run-on-startup",
    havingValue = "true",
    matchIfMissing = true)
public class SummaryRunner implements CommandLineRunner {

  private static final Path DATA = Path.of("data");

  private final JsonMapper mapper;

  public SummaryRunner(JsonMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public void run(String... args) {
    DistrictLocator locator =
        new DistrictLocator(
            DistrictBoundaryLoader.fromMsip(DATA.resolve("msip/dzielnice.json"), mapper).load());
    AddressGeocoder geocoder = AddressGeocoder.fromFile(DATA.resolve("uug.json").toFile(), mapper);
    ProcessedDataReader data = new ProcessedDataReader(DATA.resolve("processed"), mapper, geocoder);
    FacilityAssigner facilities = new FacilityAssigner(locator);

    new ImportSummaryPrinter(System.out)
        .print(
            facilities.assign(data.kindergartens()),
            facilities.assign(data.nurseries()),
            facilities.assign(data.clubs()),
            new ParkAssigner(locator).assign(data.parks()),
            new ResidentDistrictMapper(locator).assign(data.latestResidents()));
  }
}
