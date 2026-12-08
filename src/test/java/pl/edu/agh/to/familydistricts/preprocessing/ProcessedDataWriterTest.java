package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.importer.Dataset;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class ProcessedDataWriterTest {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  @TempDir Path root;

  @Test
  void writesSourcesRecordsAndIssuesToNamedFile() {
    Path outputDirectory = root.resolve("processed");
    ProcessedDataWriter writer =
        new ProcessedDataWriter(new PreprocessingProperties(outputDirectory), MAPPER);
    ProcessedDataset<Address> dataset =
        new ProcessedDataset<>(
            List.of(
                new SourceInfo(
                    Dataset.KLUBY_DZIECIECE,
                    "https://example.org/kluby",
                    LocalDate.of(2026, 7, 22),
                    null)),
            List.of(new Address("Wiedeńska", "108", null, "33-332", "Kraków")),
            List.of(new Issue("Klub Malucha", "kod pocztowy spoza Krakowa: 33-332")));

    Path file = writer.write(ProcessedFile.KLUBY_DZIECIECE, dataset);

    assertThat(file).isEqualTo(outputDirectory.resolve("kluby-dzieciece.json"));
    JsonNode json = MAPPER.readTree(file.toFile());
    assertThat(json.at("/sources/0/dataset").asString()).isEqualTo("KLUBY_DZIECIECE");
    assertThat(json.at("/sources/0/stateDate").asString()).isEqualTo("2026-07-22");
    assertThat(json.at("/records/0/street").asString()).isEqualTo("Wiedeńska");
    assertThat(json.at("/issues/0/record").asString()).isEqualTo("Klub Malucha");
  }

  @Test
  void overwritesPreviousVersion() {
    ProcessedDataWriter writer = new ProcessedDataWriter(new PreprocessingProperties(root), MAPPER);
    writer.write(ProcessedFile.PARKI, new ProcessedDataset<>(List.of(), List.of("a"), List.of()));

    Path file =
        writer.write(
            ProcessedFile.PARKI, new ProcessedDataset<>(List.of(), List.of("b"), List.of()));

    assertThat(MAPPER.readTree(file.toFile()).at("/records/0").asString()).isEqualTo("b");
  }
}
