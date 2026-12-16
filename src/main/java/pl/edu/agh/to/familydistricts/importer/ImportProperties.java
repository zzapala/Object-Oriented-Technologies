package pl.edu.agh.to.familydistricts.importer;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param cacheDirectory katalog z zapisanymi odpowiedziami
 * @param refresh {@code true} wymusza ponowne pobranie danych mimo istniejącego cache
 */
@ConfigurationProperties("family-districts.import")
public record ImportProperties(
    @DefaultValue("data/raw") Path cacheDirectory, @DefaultValue("false") boolean refresh) {}
