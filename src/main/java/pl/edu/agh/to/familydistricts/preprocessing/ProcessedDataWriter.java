package pl.edu.agh.to.familydistricts.preprocessing;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ProcessedDataWriter {

  private final Path outputDirectory;
  private final JsonMapper mapper;

  public ProcessedDataWriter(PreprocessingProperties properties, JsonMapper mapper) {
    this.outputDirectory = properties.outputDirectory();
    this.mapper = mapper;
  }

  public Path write(ProcessedFile file, ProcessedDataset<?> dataset) {
    Path target = outputDirectory.resolve(file.fileName());
    try {
      Files.createDirectories(outputDirectory);
    } catch (IOException e) {
      throw new UncheckedIOException("Nie można utworzyć katalogu " + outputDirectory, e);
    }
    mapper.writerWithDefaultPrettyPrinter().writeValue(target.toFile(), dataset);
    return target;
  }
}
