package pl.edu.agh.to.familydistricts.preprocessing;

import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Uruchamia się po {@code ImportRunner} ({@code @Order(1)}), żeby surowe zbiory już istniały. */
@Component
@Order(2)
@ConditionalOnProperty(
    name = "family-districts.preprocessing.run-on-startup",
    havingValue = "true",
    matchIfMissing = true)
public class PreprocessingRunner implements CommandLineRunner {

  private static final Logger LOG = LoggerFactory.getLogger(PreprocessingRunner.class);

  private final PreprocessingService preprocessingService;

  public PreprocessingRunner(PreprocessingService preprocessingService) {
    this.preprocessingService = preprocessingService;
  }

  @Override
  public void run(String... args) {
    List<PreprocessingResult> results = preprocessingService.preprocessAll();
    LOG.info("Przetwarzanie danych zakończone:{}{}", System.lineSeparator(), format(results));
  }

  static String format(List<PreprocessingResult> results) {
    return results.stream()
        .map(
            result ->
                "%-22s %5d rekordów, %3d uwag -> %s"
                    .formatted(
                        result.file().fileName(), result.records(), result.issues(), result.path()))
        .collect(Collectors.joining(System.lineSeparator()));
  }
}
