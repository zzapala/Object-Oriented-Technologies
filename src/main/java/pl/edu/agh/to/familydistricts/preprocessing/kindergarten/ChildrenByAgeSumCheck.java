package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import pl.edu.agh.to.familydistricts.preprocessing.Issues;

/** Suma dzieci według wieku nie zgadza się z łączną liczbą dzieci. */
class ChildrenByAgeSumCheck implements KindergartenCheck {

  @Override
  public void check(KindergartenHistory history, Issues issues) {
    history
        .years()
        .forEach(
            (schoolYear, entry) -> {
              int children = entry.year().children();
              int sumByAge =
                  entry.year().childrenByAge().values().stream().mapToInt(Integer::intValue).sum();
              if (sumByAge != children) {
                issues.add(
                    history.label(),
                    "%s: suma dzieci według wieku (%d) różni się od liczby dzieci (%d)"
                        .formatted(schoolYear, sumByAge, children));
              }
            });
  }
}
