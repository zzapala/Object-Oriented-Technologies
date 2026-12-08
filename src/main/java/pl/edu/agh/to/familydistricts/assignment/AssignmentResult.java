package pl.edu.agh.to.familydistricts.assignment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import pl.edu.agh.to.familydistricts.domain.District;

/**
 * Wynik przypisania rekordów do dzielnic.
 *
 * @param assigned rekordy w każdej dzielnicy; każda z 18 dzielnic ma wpis, także pusty
 * @param unassigned rekordy nieprzypisane wraz z powodem
 */
public record AssignmentResult<T>(Map<District, List<T>> assigned, List<Unassigned<T>> unassigned) {

  public AssignmentResult {
    Map<District, List<T>> copy = emptyBuckets();
    assigned.forEach((district, records) -> copy.put(district, List.copyOf(records)));
    assigned = Collections.unmodifiableMap(copy);
    unassigned = List.copyOf(unassigned);
  }

  public List<T> in(District district) {
    return assigned.get(district);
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

  /** Mapa z pustą listą dla każdej z 18 dzielnic. */
  static <T> Map<District, List<T>> emptyBuckets() {
    Map<District, List<T>> buckets = new EnumMap<>(District.class);
    for (District district : District.values()) {
      buckets.put(district, new ArrayList<>());
    }
    return buckets;
  }
}
