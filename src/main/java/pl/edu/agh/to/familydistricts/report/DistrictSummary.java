package pl.edu.agh.to.familydistricts.report;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import pl.edu.agh.to.familydistricts.assignment.AssignmentResult;
import pl.edu.agh.to.familydistricts.assignment.Located;
import pl.edu.agh.to.familydistricts.assignment.ParkAssignment;
import pl.edu.agh.to.familydistricts.assignment.ParkShare;
import pl.edu.agh.to.familydistricts.assignment.Unassigned;
import pl.edu.agh.to.familydistricts.domain.ChildrenClub;
import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.DistrictPopulation;
import pl.edu.agh.to.familydistricts.domain.Facility;
import pl.edu.agh.to.familydistricts.domain.Kindergarten;
import pl.edu.agh.to.familydistricts.domain.Nursery;

/**
 * Liczby podsumowania importu: wiersz dla każdej z 18 dzielnic, wiersz zbiorczy, placówki
 * nieprzypisane i kontrola, czy przypisane + nieprzypisane = zaimportowane. Samo wypisanie należy
 * do {@link ImportSummaryPrinter}.
 */
public final class DistrictSummary {

  private static final int TODDLER_MAX_AGE = 2;
  private static final int PRESCHOOL_MAX_AGE = 6;

  private final AssignmentResult<Located<Kindergarten>> kindergartens;
  private final AssignmentResult<Located<Nursery>> nurseries;
  private final AssignmentResult<Located<ChildrenClub>> clubs;
  private final ParkAssignment parks;
  private final List<DistrictPopulation> residents;
  private final Map<District, List<DistrictPopulation>> residentsByDistrict;
  private final List<SummaryRow> districtRows;

  /**
   * @param residents mieszkańcy z jednego dnia stanu, po jednym wpisie na dzielnicę
   */
  public DistrictSummary(
      AssignmentResult<Located<Kindergarten>> kindergartens,
      AssignmentResult<Located<Nursery>> nurseries,
      AssignmentResult<Located<ChildrenClub>> clubs,
      ParkAssignment parks,
      List<DistrictPopulation> residents) {
    this.kindergartens = kindergartens;
    this.nurseries = nurseries;
    this.clubs = clubs;
    this.parks = parks;
    this.residents = List.copyOf(residents);
    this.residentsByDistrict =
        this.residents.stream().collect(Collectors.groupingBy(DistrictPopulation::district));
    this.districtRows = Arrays.stream(District.values()).map(this::row).toList();
  }

  public List<SummaryRow> districtRows() {
    return districtRows;
  }

  public SummaryRow total() {
    return SummaryRow.sum("RAZEM w dzielnicach", districtRows);
  }

  public List<UnassignedFacilities> unassigned() {
    return List.of(
        new UnassignedFacilities("przedszkola", kindergartens.unassigned()),
        new UnassignedFacilities("żłobki", nurseries.unassigned()),
        new UnassignedFacilities("kluby dziecięce", clubs.unassigned()));
  }

  public List<SumCheck> checks() {
    SummaryRow total = total();
    return List.of(
        new SumCheck(
            "przedszkola",
            total.kindergartens(),
            kindergartens.unassigned().size(),
            kindergartens.total()),
        new SumCheck("żłobki", total.nurseries(), nurseries.unassigned().size(), nurseries.total()),
        new SumCheck("kluby dziecięce", total.clubs(), clubs.unassigned().size(), clubs.total()),
        new SumCheck(
            "miejsca w żłobkach i klubach",
            total.places(),
            places(unassignedRecords(nurseries)) + places(unassignedRecords(clubs)),
            places(allRecords(nurseries)) + places(allRecords(clubs))),
        new SumCheck("parki (różne)", distinctParks(), 0, parks.parkCount()),
        new SumCheck(
            "dzieci 0-2", total.children0to2(), 0, children(residents, 0, TODDLER_MAX_AGE)),
        new SumCheck(
            "dzieci 3-6",
            total.children3to6(),
            0,
            children(residents, TODDLER_MAX_AGE + 1, PRESCHOOL_MAX_AGE)));
  }

  private SummaryRow row(District district) {
    List<DistrictPopulation> population = residentsByDistrict.getOrDefault(district, List.of());
    return new SummaryRow(
        district.name() + " " + district.districtName(),
        kindergartens.in(district).size(),
        nurseries.in(district).size(),
        clubs.in(district).size(),
        places(nurseries.in(district)) + places(clubs.in(district)),
        parks.in(district).size(),
        parks.areaHa(district),
        children(population, 0, TODDLER_MAX_AGE),
        children(population, TODDLER_MAX_AGE + 1, PRESCHOOL_MAX_AGE));
  }

  /** Park leżący w kilku dzielnicach jest w kilku wierszach, ale liczy się raz. */
  private int distinctParks() {
    return (int)
        parks.shares().values().stream()
            .flatMap(List::stream)
            .map(ParkShare::park)
            .distinct()
            .count();
  }

  private static int places(List<? extends Located<? extends Facility>> facilities) {
    return facilities.stream().mapToInt(facility -> facility.record().places()).sum();
  }

  private static int children(List<DistrictPopulation> populations, int minAge, int maxAge) {
    int sum = 0;
    for (DistrictPopulation population : populations) {
      for (int age = minAge; age <= maxAge; age++) {
        sum += population.byAge().getOrDefault(age, 0);
      }
    }
    return sum;
  }

  private static <T> List<T> unassignedRecords(AssignmentResult<T> result) {
    return result.unassigned().stream().map(Unassigned::record).toList();
  }

  /** Wszystkie rekordy wejściowe: przypisane i nieprzypisane. */
  private static <T> List<T> allRecords(AssignmentResult<T> result) {
    return Stream.concat(
            result.assigned().values().stream().flatMap(List::stream),
            unassignedRecords(result).stream())
        .toList();
  }
}
