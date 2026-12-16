package pl.edu.agh.to.familydistricts;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
      "family-districts.import.run-on-startup=false",
      "family-districts.preprocessing.run-on-startup=false",
      "family-districts.summary.run-on-startup=false"
    })
class FamilyDistrictsApplicationTests {

  @Test
  void contextLoads() {}
}
