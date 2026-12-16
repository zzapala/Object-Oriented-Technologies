package pl.edu.agh.to.familydistricts.importer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class RawDataStore {

  private static final String SEPARATOR = "__";
  private static final String EXTENSION = ".json";

  private final Path root;
  private final JsonMapper mapper;

  public RawDataStore(ImportProperties properties, JsonMapper mapper) {
    this.root = properties.cacheDirectory();
    this.mapper = mapper;
  }

  public Optional<DatasetSnapshot> load(Dataset dataset) {
    return filesOf(dataset).stream()
        .findFirst()
        .map(file -> mapper.readValue(file.toFile(), DatasetSnapshot.class));
  }

  public Path save(DatasetSnapshot snapshot) {
    Dataset dataset = snapshot.dataset();
    Path file =
        directoryOf(dataset)
            .resolve(dataset.fileSlug() + SEPARATOR + snapshot.versionLabel() + EXTENSION);
    try {
      Files.createDirectories(file.getParent());
      for (Path old : filesOf(dataset)) {
        Files.delete(old);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Nie można przygotować pliku " + file, e);
    }
    mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), snapshot);
    return file;
  }

  private List<Path> filesOf(Dataset dataset) {
    Path directory = directoryOf(dataset);
    if (!Files.isDirectory(directory)) {
      return List.of();
    }
    String prefix = dataset.fileSlug() + SEPARATOR;
    try (Stream<Path> files = Files.list(directory)) {
      return files
          .filter(
              file -> {
                String name = file.getFileName().toString();
                return name.startsWith(prefix) && name.endsWith(EXTENSION);
              })
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Nie można odczytać katalogu " + directory, e);
    }
  }

  private Path directoryOf(Dataset dataset) {
    return root.resolve(dataset.source().cacheDirectory());
  }
}
