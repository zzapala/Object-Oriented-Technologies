package pl.edu.agh.to.familydistricts.importer;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import tools.jackson.databind.json.JsonMapper;

final class TestSupport {

  static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
  static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
  static final JsonMapper MAPPER = JsonMapper.builder().build();

  private TestSupport() {}
}
