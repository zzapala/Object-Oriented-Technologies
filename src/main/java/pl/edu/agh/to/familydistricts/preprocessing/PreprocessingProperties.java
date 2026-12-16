package pl.edu.agh.to.familydistricts.preprocessing;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param outputDirectory katalog na pliki wynikowe przetwarzania
 */
@ConfigurationProperties("family-districts.preprocessing")
public record PreprocessingProperties(@DefaultValue("data/processed") Path outputDirectory) {}
