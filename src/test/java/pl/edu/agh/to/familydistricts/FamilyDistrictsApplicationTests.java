package pl.edu.agh.to.familydistricts;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "family-districts.summary.enabled=false")
class FamilyDistrictsApplicationTests {

  @Test
  void contextLoads() {}
}
