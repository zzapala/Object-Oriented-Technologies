package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.InvalidRecordException;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;
import pl.edu.agh.to.familydistricts.domain.Publicness;
import pl.edu.agh.to.familydistricts.domain.Rspo;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.AddressColumns;
import pl.edu.agh.to.familydistricts.preprocessing.AddressNormalizer;
import pl.edu.agh.to.familydistricts.preprocessing.DatasetPreprocessor;
import pl.edu.agh.to.familydistricts.preprocessing.InvalidRowException;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.RawRow;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;
import tools.jackson.databind.JsonNode;

/**
 * Łączy przedszkola z SIO z kolejnych lat szkolnych po numerze RSPO.
 *
 * <p>Nazwa, adres, typ, publiczność i specyfika pochodzą z najnowszego roku, w którym placówka
 * występuje. Wiersze, których nie da się odczytać, są pomijane z uwagą; pozostałe problemy
 * zgłaszają kontrole z {@link KindergartenChecks}, które nie odrzucają rekordów.
 */
@Component
public class KindergartenPreprocessor implements DatasetPreprocessor<Kindergarten> {

  private static final Pattern AGE_COLUMN = Pattern.compile("^(\\d+) (?:lata|lat) ogółem$");
  private static final String SPECIAL = "specjalna";
  private static final String NOT_SPECIAL = "brak specyfiki";
  private static final AddressColumns ADDRESS =
      new AddressColumns("Ulica", "nrDomu", "nrLokalu", "kodPocztowy", "Miejscowosc");

  @Override
  public ProcessedFile output() {
    return ProcessedFile.PRZEDSZKOLA;
  }

  @Override
  public List<Dataset> inputs() {
    return List.of(Dataset.PRZEDSZKOLA_2024_25, Dataset.PRZEDSZKOLA_2025_26);
  }

  @Override
  public ProcessedDataset<Kindergarten> process(List<DatasetSnapshot> snapshots) {
    List<DatasetSnapshot> byYear =
        snapshots.stream()
            .sorted(Comparator.comparing(KindergartenPreprocessor::requireSchoolYear))
            .toList();
    Issues issues = new Issues();
    Map<Rspo, SortedMap<String, KindergartenEntry>> entriesByRspo = new LinkedHashMap<>();
    for (DatasetSnapshot snapshot : byYear) {
      readYear(snapshot, entriesByRspo, issues);
    }

    List<String> allYears = byYear.stream().map(DatasetSnapshot::schoolYear).toList();
    List<Kindergarten> kindergartens =
        entriesByRspo.entrySet().stream()
            .map(entry -> new KindergartenHistory(entry.getKey(), entry.getValue(), allYears))
            .map(history -> checkAndMerge(history, issues))
            .sorted(Comparator.comparing(Kindergarten::rspo))
            .toList();
    return new ProcessedDataset<>(
        byYear.stream().map(SourceInfo::of).toList(),
        kindergartens,
        issues.sortedBy(KindergartenHistory.LABEL_ORDER));
  }

  private static void readYear(
      DatasetSnapshot snapshot,
      Map<Rspo, SortedMap<String, KindergartenEntry>> entriesByRspo,
      Issues issues) {
    String schoolYear = snapshot.schoolYear();
    int rowNumber = 0;
    for (JsonNode node : snapshot.data()) {
      rowNumber++;
      RawRow row = new RawRow(node);
      try {
        KindergartenEntry entry = parse(row);
        SortedMap<String, KindergartenEntry> years =
            entriesByRspo.computeIfAbsent(entry.rspo(), rspo -> new TreeMap<>());
        if (years.putIfAbsent(schoolYear, entry) != null) {
          issues.add(
              KindergartenHistory.label(entry.rspo()),
              schoolYear + ": powtórzony numer RSPO, pominięto kolejny wiersz");
        }
      } catch (InvalidRowException | InvalidRecordException e) {
        issues.skippedRow(rowLabel(row, schoolYear, rowNumber), e.getMessage());
      }
    }
  }

  private static Kindergarten checkAndMerge(KindergartenHistory history, Issues issues) {
    KindergartenChecks.ALL.forEach(check -> check.check(history, issues));
    return merge(history);
  }

  private static Kindergarten merge(KindergartenHistory history) {
    KindergartenEntry latest = history.latest();
    SortedMap<String, KindergartenYear> years = new TreeMap<>();
    history.years().forEach((schoolYear, entry) -> years.put(schoolYear, entry.year()));
    return new Kindergarten(
        latest.rspo(),
        latest.name(),
        latest.type(),
        latest.publicness(),
        latest.special(),
        latest.address(),
        years);
  }

  private static KindergartenEntry parse(RawRow row) {
    Address address = AddressNormalizer.normalize(row, ADDRESS);
    KindergartenYear year =
        new KindergartenYear(
            row.requiredInt("lb_miejsc"),
            row.requiredInt("lb_oddzialow"),
            row.requiredInt("lb_ucz_ogolem"),
            childrenByAge(row));
    return new KindergartenEntry(
        Rspo.of(row.requiredText("RSPO")),
        AddressNormalizer.clean(row.requiredText("NazwaPlacowki")),
        KindergartenType.fromSourceLabel(row.requiredText("TypPodmiotu")),
        Publicness.fromSourceLabel(row.requiredText("Publicznosc")),
        special(row.requiredText("SpecyfikaSzkoly")),
        address,
        year);
  }

  private static SortedMap<Integer, Integer> childrenByAge(RawRow row) {
    SortedMap<Integer, Integer> byAge = new TreeMap<>();
    for (String field : row.fieldNames()) {
      Matcher age = AGE_COLUMN.matcher(field);
      if (age.matches()) {
        byAge.put(Integer.valueOf(age.group(1)), row.intOrZero(field));
      }
    }
    return byAge;
  }

  private static boolean special(String value) {
    if (value.equalsIgnoreCase(SPECIAL)) {
      return true;
    }
    if (value.equalsIgnoreCase(NOT_SPECIAL)) {
      return false;
    }
    throw new InvalidRowException(
        "nieznana wartość „%s”, oczekiwano „%s” albo „%s”".formatted(value, SPECIAL, NOT_SPECIAL));
  }

  private static String requireSchoolYear(DatasetSnapshot snapshot) {
    return Objects.requireNonNull(
        snapshot.schoolYear(), () -> "zbiór " + snapshot.dataset() + " nie ma roku szkolnego");
  }

  private static String rowLabel(RawRow row, String schoolYear, int rowNumber) {
    return row.text("RSPO")
        .flatMap(Rspo::parse)
        .map(KindergartenHistory::label)
        .orElseGet(() -> "%s, wiersz %d".formatted(schoolYear, rowNumber));
  }
}
