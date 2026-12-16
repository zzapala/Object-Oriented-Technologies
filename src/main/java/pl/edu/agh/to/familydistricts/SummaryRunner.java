package pl.edu.agh.to.familydistricts;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.assignment.FacilityAssigner;
import pl.edu.agh.to.familydistricts.assignment.ParkAssignment;
import pl.edu.agh.to.familydistricts.data.ProcessedDataReader;
import pl.edu.agh.to.familydistricts.report.DistrictSummary;
import pl.edu.agh.to.familydistricts.report.ImportSummaryPrinter;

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

  private final ObjectProvider<FacilityAssigner> facilities;
  private final ObjectProvider<ProcessedDataReader> data;
  private final ImportSummaryPrinter printer;

  /**
   * Przypisanie i odczyt plików dostaje przez {@link ObjectProvider}, bo granice dzielnic i pliki
   * przetwarzania powstają dopiero w poprzednich runnerach.
   */
  public SummaryRunner(
      ObjectProvider<FacilityAssigner> facilities,
      ObjectProvider<ProcessedDataReader> data,
      ImportSummaryPrinter printer) {
    this.facilities = facilities;
    this.data = data;
    this.printer = printer;
  }

  @Override
  public void run(String... args) {
    FacilityAssigner assigner = facilities.getObject();
    ProcessedDataReader reader = data.getObject();
    printer.print(
        new DistrictSummary(
            assigner.assign(reader.kindergartens()),
            assigner.assign(reader.nurseries()),
            assigner.assign(reader.clubs()),
            ParkAssignment.of(reader.parks()),
            reader.latestResidents()));
  }
}
