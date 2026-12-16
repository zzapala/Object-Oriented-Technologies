package pl.edu.agh.to.familydistricts.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class KindergartenTest {

  private static final Address ADDRESS = new Address("Grażyny", "18", "31-217", "Kraków");

  @Test
  void mapsSourceTypeLabels() {
    assertThat(KindergartenType.fromSourceLabel("Przedszkole"))
        .isEqualTo(KindergartenType.KINDERGARTEN);
    assertThat(KindergartenType.fromSourceLabel("Oddział przedszkolny w szkole podstawowej"))
        .isEqualTo(KindergartenType.PRESCHOOL_CLASS_IN_PRIMARY_SCHOOL);
    assertThat(KindergartenType.fromSourceLabel("punkt przedszkolny"))
        .isEqualTo(KindergartenType.PRESCHOOL_POINT);
  }

  @Test
  void rejectsUnknownType() {
    assertThatThrownBy(() -> KindergartenType.fromSourceLabel("Żłobek"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Żłobek");
  }

  @Test
  void yearRejectsNegativeCounts() {
    assertThatThrownBy(() -> new KindergartenYear(-1, 1, 0, Map.of()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("places");
    assertThatThrownBy(() -> new KindergartenYear(10, 1, 3, Map.of(3, -3)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("childrenByAge.3");
  }

  @Test
  void yearKeepsAgesSortedAndImmutable() {
    TreeMap<Integer, Integer> byAge = new TreeMap<>(Map.of(4, 1, 2, 2));
    KindergartenYear year = new KindergartenYear(10, 1, 3, byAge);

    byAge.put(5, 7);

    assertThat(year.childrenByAge()).containsExactly(Map.entry(2, 2), Map.entry(4, 1));
  }

  @Test
  void requiresAtLeastOneYear() {
    assertThatThrownBy(
            () ->
                new Kindergarten(
                    Rspo.of("1"),
                    "P",
                    KindergartenType.KINDERGARTEN,
                    Publicness.PUBLIC,
                    false,
                    ADDRESS,
                    new TreeMap<>()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("RSPO 1");
  }
}
