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
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.AddressNormalizer;
import pl.edu.agh.to.familydistricts.preprocessing.DatasetPreprocessor;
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
 * zgłaszają kontrole ({@link KindergartenCheck}), które nie odrzucają rekordów.
 */
@Component
public class KindergartenPreprocessor implements DatasetPreprocessor<Kindergarten> {

  private static final Pattern AGE_COLUMN = Pattern.compile("^(\\d+) (?:lata|lat) ogółem$");
  private static final String PUBLIC = "publiczna";
  private static final String NOT_PUBLIC = "niepubliczna";
  private static final String SPECIAL = "specjalna";
  private static final String NOT_SPECIAL = "brak specyfiki";

  /** Numery RSPO są liczbami, więc „RSPO 999” ma być przed „RSPO 1000”. */
  private static final Comparator<String> RSPO_ORDER =
      Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder());

  private static final List<KindergartenCheck> CHECKS =
      List.of(
          new MissingSchoolYearCheck(),
          new AddressChangeCheck(),
          new OverCapacityCheck(),
          new ChildrenByAgeSumCheck());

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
    Map<String, SortedMap<String, KindergartenEntry>> entriesByRspo = new LinkedHashMap<>();
    for (DatasetSnapshot snapshot : byYear) {
      readYear(snapshot, entriesByRspo, issues);
    }

    List<String> allYears = byYear.stream().map(DatasetSnapshot::schoolYear).toList();
    List<Kindergarten> kindergartens =
        entriesByRspo.entrySet().stream()
            .map(entry -> new KindergartenHistory(entry.getKey(), entry.getValue(), allYears))
            .map(history -> checkAndMerge(history, issues))
            .sorted(Comparator.comparing(Kindergarten::rspo, RSPO_ORDER))
            .toList();
    return new ProcessedDataset<>(
        byYear.stream().map(SourceInfo::of).toList(), kindergartens, issues.sortedBy(RSPO_ORDER));
  }

  static String label(String rspo) {
    return "RSPO " + rspo;
  }

  private static void readYear(
      DatasetSnapshot snapshot,
      Map<String, SortedMap<String, KindergartenEntry>> entriesByRspo,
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
              label(entry.rspo()),
              schoolYear + ": powtórzony numer RSPO, pominięto kolejny wiersz");
        }
      } catch (IllegalArgumentException e) {
        issues.skippedRow(rowLabel(row, schoolYear, rowNumber), e.getMessage());
      }
    }
  }

  private static Kindergarten checkAndMerge(KindergartenHistory history, Issues issues) {
    CHECKS.forEach(check -> check.check(history, issues));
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
        latest.publicFacility(),
        latest.special(),
        latest.address(),
        years);
  }

  private static KindergartenEntry parse(RawRow row) {
    Address address =
        AddressNormalizer.normalize(
            row.text("Ulica"),
            row.text("nrDomu"),
            row.text("nrLokalu"),
            row.text("kodPocztowy"),
            row.text("Miejscowosc"));
    KindergartenYear year =
        new KindergartenYear(
            row.requiredInt("lb_miejsc"),
            row.requiredInt("lb_oddzialow"),
            row.requiredInt("lb_ucz_ogolem"),
            childrenByAge(row));
    return new KindergartenEntry(
        row.requiredText("RSPO"),
        AddressNormalizer.clean(row.requiredText("NazwaPlacowki")),
        KindergartenType.fromSourceLabel(row.requiredText("TypPodmiotu")),
        flag(row.requiredText("Publicznosc"), PUBLIC, NOT_PUBLIC),
        flag(row.requiredText("SpecyfikaSzkoly"), SPECIAL, NOT_SPECIAL),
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

  private static boolean flag(String value, String yes, String no) {
    if (value.equalsIgnoreCase(yes)) {
      return true;
    }
    if (value.equalsIgnoreCase(no)) {
      return false;
    }
    throw new IllegalArgumentException(
        "nieznana wartość „%s”, oczekiwano „%s” albo „%s”".formatted(value, yes, no));
  }

  private static String requireSchoolYear(DatasetSnapshot snapshot) {
    return Objects.requireNonNull(
        snapshot.schoolYear(), () -> "zbiór " + snapshot.dataset() + " nie ma roku szkolnego");
  }

  private static String rowLabel(RawRow row, String schoolYear, int rowNumber) {
    String rspo = row.text("RSPO");
    return rspo != null ? label(rspo) : "%s, wiersz %d".formatted(schoolYear, rowNumber);
  }
}
