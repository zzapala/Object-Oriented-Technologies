package pl.edu.agh.to.familydistricts.data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.edu.agh.to.familydistricts.assignment.Locatable;
import pl.edu.agh.to.familydistricts.assignment.MultiDistrictArea;
import pl.edu.agh.to.familydistricts.assignment.Point;
import pl.edu.agh.to.familydistricts.assignment.RomanNumeral;
import pl.edu.agh.to.familydistricts.report.HasPlaces;
import pl.edu.agh.to.familydistricts.report.ResidentGroup;

/**
 * Rekordy z plików {@code data/processed/*.json}. Pola odpowiadają JSON-owi; pozostałe pola pliku
 * są pomijane. Współrzędnych ({@code point}) nie ma w plikach, uzupełnia je {@link
 * ProcessedDataReader} na podstawie geokodowania.
 */
public final class ProcessedRecords {

  private ProcessedRecords() {}

  public record Address(
      String street, String building, String unit, String postalCode, String city) {

    @Override
    public String toString() {
      return "%s %s, %s".formatted(street, building, postalCode);
    }
  }

  /** Żłobek albo klub dziecięcy; kluby nie mają {@code kind}. */
  public record ChildcareFacility(
      String name, String kind, Address address, int places, Point point)
      implements Locatable, HasPlaces {

    @Override
    public Optional<Point> location() {
      return Optional.ofNullable(point);
    }

    ChildcareFacility withPoint(Point newPoint) {
      return new ChildcareFacility(name, kind, address, places, newPoint);
    }

    @Override
    public String toString() {
      return "%s (%s)".formatted(name, address);
    }
  }

  public record Kindergarten(String rspo, String name, String type, Address address, Point point)
      implements Locatable {

    @Override
    public Optional<Point> location() {
      return Optional.ofNullable(point);
    }

    Kindergarten withPoint(Point newPoint) {
      return new Kindergarten(rspo, name, type, address, newPoint);
    }

    @Override
    public String toString() {
      return "RSPO %s %s (%s)".formatted(rspo, name, address);
    }
  }

  public record Park(String name, String kind, List<String> districts, double areaHa)
      implements MultiDistrictArea {

    @Override
    public String toString() {
      return name;
    }
  }

  /**
   * Zameldowani w jednej dzielnicy na dzień stanu.
   *
   * @param district numer rzymski dzielnicy
   * @param byAge liczba osób według wieku (klucz: wiek w latach), policzona w preprocessingu
   */
  public record Residents(String district, LocalDate stateDate, Map<String, Integer> byAge)
      implements ResidentGroup {

    private static final int UNKNOWN_DISTRICT = -1;

    /** Numer dzielnicy; {@code -1}, gdy numer rzymski jest niepoprawny. */
    @Override
    public int districtNumber() {
      try {
        return RomanNumeral.toInt(district);
      } catch (IllegalArgumentException e) {
        return UNKNOWN_DISTRICT;
      }
    }

    @Override
    public int children0to2() {
      return peopleAged(0, 2);
    }

    @Override
    public int children3to6() {
      return peopleAged(3, 6);
    }

    private int peopleAged(int from, int to) {
      int sum = 0;
      for (int age = from; age <= to; age++) {
        sum += byAge.getOrDefault(Integer.toString(age), 0);
      }
      return sum;
    }

    @Override
    public String toString() {
      return "dzielnica %s, stan %s".formatted(district, stateDate);
    }
  }
}
