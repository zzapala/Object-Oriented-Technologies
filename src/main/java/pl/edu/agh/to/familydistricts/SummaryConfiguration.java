package pl.edu.agh.to.familydistricts;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import pl.edu.agh.to.familydistricts.assignment.DistrictBoundaryParser;
import pl.edu.agh.to.familydistricts.assignment.DistrictLocator;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.data.AddressGeocoder;
import pl.edu.agh.to.familydistricts.data.ProcessedDataReader;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.MissingDatasetException;
import pl.edu.agh.to.familydistricts.importer.RawDataStore;
import pl.edu.agh.to.familydistricts.preprocessing.PreprocessingProperties;
import pl.edu.agh.to.familydistricts.report.ImportSummaryPrinter;
import tools.jackson.databind.json.JsonMapper;

/**
 * Obiekty potrzebne do podsumowania. Granice dzielnic powstają leniwie, dopiero przy pierwszym
 * użyciu: przy pierwszym uruchomieniu trafiają do cache importu dopiero w {@code ImportRunner}.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(
    name = "family-districts.summary.run-on-startup",
    havingValue = "true",
    matchIfMissing = true)
public class SummaryConfiguration {

  @Bean
  @Lazy
  public DistrictLocator districtLocator(RawDataStore rawDataStore) {
    return rawDataStore
        .load(Dataset.DZIELNICE)
        .map(snapshot -> new DistrictLocator(DistrictBoundaryParser.parse(snapshot.data())))
        .orElseThrow(() -> new MissingDatasetException(Dataset.DZIELNICE));
  }

  @Bean
  @Lazy
  public FacilityAssigner facilityAssigner(DistrictLocator districtLocator) {
    return new FacilityAssigner(districtLocator);
  }

  @Bean
  @Lazy
  public AddressGeocoder addressGeocoder(SummaryProperties properties, JsonMapper mapper) {
    return AddressGeocoder.fromFile(properties.geocodingResults().toFile(), mapper);
  }

  @Bean
  @Lazy
  public ProcessedDataReader processedDataReader(
      PreprocessingProperties preprocessing, JsonMapper mapper, AddressGeocoder addressGeocoder) {
    return new ProcessedDataReader(preprocessing.outputDirectory(), mapper, addressGeocoder);
  }

  @Bean
  public ImportSummaryPrinter importSummaryPrinter() {
    return new ImportSummaryPrinter(System.out);
  }
}
