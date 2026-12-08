package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import java.util.List;
import pl.edu.agh.to.familydistricts.preprocessing.Issues;

/** Placówka nie występuje w którymś z przetwarzanych lat szkolnych. */
class MissingSchoolYearCheck implements KindergartenCheck {

  @Override
  public void check(KindergartenHistory history, Issues issues) {
    List<String> missing =
        history.allSchoolYears().stream()
            .filter(year -> !history.years().containsKey(year))
            .toList();
    if (!missing.isEmpty()) {
      issues.add(history.label(), "brak w roku szkolnym " + String.join(", ", missing));
    }
  }
}
