package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class DatasetTest {

  @Test
  void fileSlugIsLowercaseWithHyphens() {
    assertThat(Dataset.ZLOBKI_NA_ZLECENIE_GMINY.fileSlug()).isEqualTo("zlobki-na-zlecenie-gminy");
  }

  @Test
  void everySourceHasItsOwnCacheDirectory() {
    assertThat(Dataset.KLUBY_DZIECIECE.source().cacheDirectory()).isEqualTo("um");
    assertThat(Dataset.PRZEDSZKOLA_2024_25.source().cacheDirectory()).isEqualTo("sio");
    assertThat(Dataset.DZIELNICE.source().cacheDirectory()).isEqualTo("msip");
  }

  @Test
  void residentsTablesContainStateDate() {
    assertThat(Dataset.MIESZKANCY_2024.source())
        .isEqualTo(
            new PortalTable(
                "opendata-mieszkancy-pobyt-staly",
                "zameldowani-na-pobyt-staly-31-12-2024",
                "mieszkancy-zameldowani-na-pobyt-staly"));
  }

  @Test
  void fileSlugsAreUnique() {
    assertThat(Arrays.stream(Dataset.values()).map(Dataset::fileSlug).distinct())
        .hasSize(Dataset.values().length);
  }
}
