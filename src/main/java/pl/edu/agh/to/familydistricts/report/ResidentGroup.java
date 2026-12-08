package pl.edu.agh.to.familydistricts.report;

import pl.edu.agh.to.familydistricts.assignment.DistrictNumbered;

/** Zameldowane dzieci z jednej dzielnicy, już podzielone na grupy wieku przez preprocessing. */
public interface ResidentGroup extends DistrictNumbered {

  int children0to2();

  int children3to6();
}
