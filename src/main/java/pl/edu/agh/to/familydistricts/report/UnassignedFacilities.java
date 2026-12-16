package pl.edu.agh.to.familydistricts.report;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import pl.edu.agh.to.familydistricts.assignment.Unassigned;
import pl.edu.agh.to.familydistricts.assignment.UnassignedReason;

/** Placówki jednego zbioru, których nie udało się przypisać do dzielnicy. */
public record UnassignedFacilities(String dataset, List<? extends Unassigned<?>> entries) {

  public UnassignedFacilities {
    entries = List.copyOf(entries);
  }

  /** Liczba placówek według powodu, w kolejności powodów. */
  public Map<UnassignedReason, Long> countByReason() {
    return entries.stream()
        .collect(Collectors.groupingBy(Unassigned::reason, TreeMap::new, Collectors.counting()));
  }
}
