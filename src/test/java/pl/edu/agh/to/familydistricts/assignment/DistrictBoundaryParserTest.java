package pl.edu.agh.to.familydistricts.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

class DistrictBoundaryParserTest {

  @Test
  void parsesAllEighteenDistrictsSortedByNumber() {
    List<District> districts = TestDistricts.districts();

    assertThat(districts).hasSize(18);
    assertThat(districts).extracting(District::number).containsExactly(rangeOneToEighteen());
    assertThat(districts.getFirst().romanNumber()).isEqualTo("I");
    assertThat(districts.getFirst().name()).isEqualTo("Stare Miasto");
    assertThat(districts.getLast().toString()).isEqualTo("XVIII Nowa Huta");
    assertThat(districts).allSatisfy(d -> assertThat(d.boundary().rings()).isNotEmpty());
  }

  @Test
  void rejectsWrongNumberOfDistricts() {
    ArrayNode features = (ArrayNode) TestDistricts.msipFeatures().deepCopy();
    features.remove(0);

    assertThatThrownBy(() -> DistrictBoundaryParser.parse(features))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("18");
  }

  @Test
  void rejectsDuplicatedDistrict() {
    ArrayNode features = (ArrayNode) TestDistricts.msipFeatures().deepCopy();
    features.set(1, features.get(0).deepCopy());

    assertThatThrownBy(() -> DistrictBoundaryParser.parse(features))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejectsMismatchedRomanNumber() {
    ArrayNode features = (ArrayNode) TestDistricts.msipFeatures().deepCopy();
    ((ObjectNode) features.get(0).get("attributes")).put("nr_dzielni", "V");

    assertThatThrownBy(() -> DistrictBoundaryParser.parse(features))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("nr_dzielni");
  }

  @Test
  void rejectsNonArray() {
    JsonNode notArray = TestDistricts.MAPPER.createObjectNode();

    assertThatThrownBy(() -> DistrictBoundaryParser.parse(notArray))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Integer[] rangeOneToEighteen() {
    Integer[] numbers = new Integer[18];
    for (int i = 0; i < 18; i++) {
      numbers[i] = i + 1;
    }
    return numbers;
  }
}
