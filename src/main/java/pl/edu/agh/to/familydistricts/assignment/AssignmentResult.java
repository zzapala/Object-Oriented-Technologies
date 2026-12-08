package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Wynik przypisania rekordów do dzielnic.
 *
 * @param assigned rekordy w każdej dzielnicy; każda dzielnica ma wpis, także pusty
 * @param unassigned rekordy nieprzypisane wraz z powodem
 */
public record AssignmentResult<T>(Map<District, List<T>> assigned, List<Unassigned<T>> unassigned) {

  public AssignmentResult {
    Map<District, List<T>> copy = new LinkedHashMap<>();
    assigned.forEach((district, records) -> copy.put(district, List.copyOf(records)));
    assigned = Collections.unmodifiableMap(copy);
    unassigned = List.copyOf(unassigned);
  }

  public List<T> in(District district) {
    return assigned.getOrDefault(district, List.of());
  }

  public int assignedCount() {
    return assigned.values().stream().mapToInt(List::size).sum();
  }

  /** Liczba wszystkich rekordów: przypisanych i nieprzypisanych. */
  public int total() {
    return assignedCount() + unassigned.size();
  }

  public Map<UnassignedReason, List<Unassigned<T>>> unassignedByReason() {
    Map<UnassignedReason, List<Unassigned<T>>> byReason = new EnumMap<>(UnassignedReason.class);
    for (Unassigned<T> entry : unassigned) {
      byReason.computeIfAbsent(entry.reason(), reason -> new ArrayList<>()).add(entry);
    }
    byReason.replaceAll((reason, entries) -> List.copyOf(entries));
    return Collections.unmodifiableMap(byReason);
  }

  static <T> Map<District, List<T>> emptyBuckets(List<District> districts) {
    Map<District, List<T>> buckets = new LinkedHashMap<>();
    districts.forEach(district -> buckets.put(district, new ArrayList<>()));
    return buckets;
  }
}
