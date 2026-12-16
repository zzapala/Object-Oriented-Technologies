package pl.edu.agh.to.familydistricts.preprocessing.parks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.InvalidRecordException;
import pl.edu.agh.to.familydistricts.domain.Park;
import pl.edu.agh.to.familydistricts.domain.ParkType;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import pl.edu.agh.to.familydistricts.importer.DatasetSnapshot;
import pl.edu.agh.to.familydistricts.preprocessing.AddressNormalizer;
import pl.edu.agh.to.familydistricts.preprocessing.DatasetPreprocessor;
import pl.edu.agh.to.familydistricts.preprocessing.InvalidRowException;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;
import pl.edu.agh.to.familydistricts.preprocessing.PolishCollation;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedDataset;
import pl.edu.agh.to.familydistricts.preprocessing.ProcessedFile;
import pl.edu.agh.to.familydistricts.preprocessing.RawRow;
import pl.edu.agh.to.familydistricts.preprocessing.SourceInfo;
import tools.jackson.databind.JsonNode;

/**
 * Przetwarza tabelę parków miejskich. Kolumna {@code Dzielnica} zamienia się w listę numerów
 * rzymskich: {@code "I, II, VII"} → {@code [I, II, VII]}, {@code "IX Łagiewniki - Borek Fałęcki"} →
 * {@code [IX]}. Jeśli nazwa po numerze nie pasuje do dzielnicy, decyduje numer, a park dostaje
 * uwagę.
 */
@Component
public class ParkPreprocessor implements DatasetPreprocessor<Park> {

  private static final Pattern DISTRICT_PART =
      Pattern.compile("^([IVXL]+)\\b\\s*(.*)$", Pattern.CASE_INSENSITIVE);

  @Override
  public ProcessedFile output() {
    return ProcessedFile.PARKI;
  }

  @Override
  public List<Dataset> inputs() {
    return List.of(Dataset.PARKI);
  }

  @Override
  public ProcessedDataset<Park> process(List<DatasetSnapshot> snapshots) {
    Issues issues = new Issues();
    List<Park> parks = new ArrayList<>();
    for (DatasetSnapshot snapshot : snapshots) {
      int rowNumber = 0;
      for (JsonNode node : snapshot.data()) {
        rowNumber++;
        RawRow row = new RawRow(node);
        String position = "%s, wiersz %d".formatted(snapshot.dataset().fileSlug(), rowNumber);
        String label = row.text("Nazwa").map(AddressNormalizer::clean).orElse(position);
        try {
          parks.add(parse(row, label, issues));
        } catch (InvalidRowException | InvalidRecordException e) {
          issues.skippedRow(label, e.getMessage());
        }
      }
    }
    parks.sort(Comparator.comparing(Park::name, PolishCollation.ORDER));
    return new ProcessedDataset<>(
        snapshots.stream().map(SourceInfo::of).toList(),
        parks,
        issues.sortedBy(PolishCollation.ORDER));
  }

  /**
   * Uwagi o nazwach dzielnic trafiają do {@code issues} dopiero wtedy, gdy cały wiersz jest
   * poprawny.
   */
  private static Park parse(RawRow row, String label, Issues issues) {
    List<String> notes = new ArrayList<>();
    Park park =
        new Park(
            AddressNormalizer.clean(row.requiredText("Nazwa")),
            ParkType.fromSourceLabel(row.requiredText("Typ")),
            districts(row.requiredText("Dzielnica"), notes),
            row.requiredDouble("Powierzchnia_ha"));
    notes.forEach(note -> issues.add(label, note));
    return park;
  }

  /**
   * Lista dzielnic z kolumny {@code Dzielnica}, np. {@code "I, II, VII"}. Nazwy niepasujące do
   * numeru dopisuje do {@code notes}.
   */
  static List<District> districts(String value, List<String> notes) {
    List<District> districts = new ArrayList<>();
    for (String part : value.split(",")) {
      Matcher matcher = DISTRICT_PART.matcher(part.strip());
      if (!matcher.matches()) {
        throw new InvalidRowException("nie rozpoznano dzielnicy „" + part.strip() + "”");
      }
      District district = District.fromRoman(matcher.group(1));
      String districtName = matcher.group(2);
      if (!districtName.isEmpty() && !district.matchesLabel(part)) {
        notes.add(
            "nazwa „%s” nie pasuje do dzielnicy %s (%s); przyjęto numer"
                .formatted(part.strip(), district, district.districtName()));
      }
      districts.add(district);
    }
    return districts;
  }
}
