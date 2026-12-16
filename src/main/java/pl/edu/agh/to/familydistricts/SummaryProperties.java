package pl.edu.agh.to.familydistricts;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param geocodingResults plik z wynikami geokodowania adresów placówek (UUG)
 */
@ConfigurationProperties("family-districts.summary")
public record SummaryProperties(@DefaultValue("data/uug.json") Path geocodingResults) {}
