package pl.edu.agh.to.familydistricts;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.assignment.TestDistricts;
import pl.edu.agh.to.familydistricts.data.AddressGeocoder;
import pl.edu.agh.to.familydistricts.data.ProcessedDataReader;
import pl.edu.agh.to.familydistricts.report.ImportSummaryPrinter;

/** Na wycinkach plików z {@code data/processed} i granicach dzielnic z zasobów testowych. */
class SummaryRunnerTest {

  @Test
  void printsSummaryOfProcessedData() {
    ProcessedDataReader reader =
        new ProcessedDataReader(
            resource("/data/processed"),
            TestDistricts.MAPPER,
            AddressGeocoder.fromJson(TestDistricts.geocodedAddresses()));
    StaticListableBeanFactory beans =
        new StaticListableBeanFactory(
            Map.of(
                "facilityAssigner",
                new FacilityAssigner(TestDistricts.locator()),
                "processedDataReader",
                reader));
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    new SummaryRunner(
            beans.getBeanProvider(FacilityAssigner.class),
            beans.getBeanProvider(ProcessedDataReader.class),
            new ImportSummaryPrinter(new PrintStream(buffer, true, StandardCharsets.UTF_8)))
        .run();

    String output = buffer.toString(StandardCharsets.UTF_8);
    assertThat(output).startsWith("PODSUMOWANIE IMPORTU").contains("RAZEM w dzielnicach");
    assertThat(output).doesNotContain("NIEZGODNE");
  }

  private static Path resource(String path) {
    try {
      return Path.of(Objects.requireNonNull(SummaryRunnerTest.class.getResource(path)).toURI());
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }
}
