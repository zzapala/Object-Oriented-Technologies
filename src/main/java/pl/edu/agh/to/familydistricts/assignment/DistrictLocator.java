package pl.edu.agh.to.familydistricts.assignment;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Wyszukuje dzielnicę po punkcie (ray casting) albo po numerze. */
public final class DistrictLocator {

  private final List<District> districts;
  private final Map<Integer, District> byNumber;

  public DistrictLocator(List<District> districts) {
    this.districts = List.copyOf(districts);
    this.byNumber =
        this.districts.stream().collect(Collectors.toMap(District::number, Function.identity()));
  }

  public List<District> districts() {
    return districts;
  }

  /** Pierwsza dzielnica, której granica zawiera punkt; dzielnice nie nachodzą na siebie. */
  public Optional<District> locate(Point point) {
    return districts.stream().filter(district -> district.contains(point)).findFirst();
  }

  public Optional<District> byNumber(int number) {
    return Optional.ofNullable(byNumber.get(number));
  }
}
