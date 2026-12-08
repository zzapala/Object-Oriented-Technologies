package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import pl.edu.agh.to.familydistricts.preprocessing.Issues;

/** W którymś roku szkolnym placówka ma więcej dzieci niż miejsc. */
class OverCapacityCheck implements KindergartenCheck {

  @Override
  public void check(KindergartenHistory history, Issues issues) {
    history
        .years()
        .forEach(
            (schoolYear, entry) -> {
              int children = entry.year().children();
              int places = entry.year().places();
              if (children > places) {
                issues.add(
                    history.label(),
                    "%s: więcej dzieci (%d) niż miejsc (%d)"
                        .formatted(schoolYear, children, places));
              }
            });
  }
}
