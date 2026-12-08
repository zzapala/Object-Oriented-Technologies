package pl.edu.agh.to.familydistricts.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.edu.agh.to.familydistricts.assignment.District;
import tools.jackson.databind.json.JsonMapper;

class DistrictBoundaryLoaderTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();
  private static final String MSIP_RESPONSE = readResource("/assignment/dzielnice-msip.json");

  @TempDir Path directory;

  private static String readResource(String path) {
    try (InputStream in = DistrictBoundaryLoaderTest.class.getResourceAsStream(path)) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  void downloadsOnceAndThenReadsFromCache() {
    Path cache = directory.resolve("msip/dzielnice.json");
    AtomicInteger downloads = new AtomicInteger();
    Supplier<String> download =
        () -> {
          downloads.incrementAndGet();
          return MSIP_RESPONSE;
        };

    var first = new DistrictBoundaryLoader(cache, MAPPER, download).load();
    var second = new DistrictBoundaryLoader(cache, MAPPER, download).load();

    assertThat(first).hasSize(18);
    assertThat(second)
        .extracting(District::name)
        .isEqualTo(first.stream().map(District::name).toList());
    assertThat(downloads).hasValue(1);
    assertThat(cache).exists();
  }

  @Test
  void usesExistingFileWithoutDownloading() throws IOException {
    Path cache = directory.resolve("dzielnice.json");
    Files.writeString(cache, MSIP_RESPONSE);

    var districts =
        new DistrictBoundaryLoader(
                cache,
                MAPPER,
                () -> {
                  throw new AssertionError("nie powinno pobierać");
                })
            .load();

    assertThat(districts).hasSize(18);
  }

  @Test
  void rejectsTruncatedResponse() {
    Path cache = directory.resolve("dzielnice.json");
    String truncated = "{\"exceededTransferLimit\": true, \"features\": []}";

    var loader = new DistrictBoundaryLoader(cache, MAPPER, () -> truncated);

    assertThatThrownBy(loader::load).hasMessageContaining("exceededTransferLimit");
  }
}
