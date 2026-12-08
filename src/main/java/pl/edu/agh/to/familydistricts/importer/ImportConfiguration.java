package pl.edu.agh.to.familydistricts.importer;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ImportConfiguration {

  @Bean
  public Clock clock() {
    return Clock.systemDefaultZone();
  }
}
