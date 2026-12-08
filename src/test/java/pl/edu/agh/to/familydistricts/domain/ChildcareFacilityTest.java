package pl.edu.agh.to.familydistricts.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ChildcareFacilityTest {

  private static final Address ADDRESS = new Address("Wiedeńska", "108", null, "30-147", "Kraków");

  @Test
  void acceptsValidNurseryAndClub() {
    assertThat(new Nursery("Żłobek", NurseryKind.PRIVATE, ADDRESS, 44).places()).isEqualTo(44);
    assertThat(new ChildrenClub("Klub", ADDRESS, 0).places()).isZero();
  }

  @Test
  void rejectsBlankNameNegativePlacesAndMissingParts() {
    assertThatThrownBy(() -> new ChildrenClub(" ", ADDRESS, 1))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("name");
    assertThatThrownBy(() -> new ChildrenClub(null, ADDRESS, 1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new ChildrenClub("Klub", ADDRESS, -1))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("places");
    assertThatThrownBy(() -> new ChildrenClub("Klub", null, 1))
        .isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> new Nursery("Żłobek", null, ADDRESS, 1))
        .isInstanceOf(NullPointerException.class);
  }
}
