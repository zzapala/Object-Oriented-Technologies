package pl.edu.agh.to.familydistricts.importer;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@ConditionalOnProperty(
    name = "family-districts.import.run-on-startup",
    havingValue = "true",
    matchIfMissing = true)
public class ImportRunner implements CommandLineRunner {

  private static final Logger LOG = LoggerFactory.getLogger(ImportRunner.class);

  private final ImportService importService;

  public ImportRunner(ImportService importService) {
    this.importService = importService;
  }

  @Override
  public void run(String... args) {
    List<ImportResult> results = importService.importAll();
    String summary = ImportSummary.format(results);
    LOG.info("Import danych zakończony:{}{}", System.lineSeparator(), summary);
  }
}
