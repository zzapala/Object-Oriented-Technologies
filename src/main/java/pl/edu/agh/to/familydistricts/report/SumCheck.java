package pl.edu.agh.to.familydistricts.report;

/** Kontrola sum: przypisane do dzielnic + nieprzypisane = zaimportowane. */
public record SumCheck(String label, int inDistricts, int unassigned, int imported) {

  public boolean passed() {
    return inDistricts + unassigned == imported;
  }
}
