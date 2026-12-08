package pl.edu.agh.to.familydistricts.preprocessing;

import java.nio.file.Path;

public record PreprocessingResult(ProcessedFile file, Path path, int records, int issues) {}
