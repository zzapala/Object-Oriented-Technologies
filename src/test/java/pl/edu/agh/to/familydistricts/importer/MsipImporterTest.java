package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MsipImporterTest {

  private static final MsipLayer LAYER =
      new MsipLayer("https://msip.test/MapServer/0", "id_dzielni,nazwa");
  private static final String COUNT =
      "https://msip.test/MapServer/0/query?where=1%3D1&returnCountOnly=true&f=json";

  private final FakeHttpFetcher fetcher = new FakeHttpFetcher();
  private final MsipImporter importer =
      new MsipImporter(fetcher, TestSupport.MAPPER, TestSupport.CLOCK);

  @Test
  void followsPagesWhileTransferLimitIsExceeded() {
    fetcher
        .respond(COUNT, "{\"count\":3}")
        .respond(
            page(0),
            """
                        {"features":[%s,%s],"exceededTransferLimit":true}"""
                .formatted(feature(1, "Stare Miasto"), feature(2, "Grzegórzki")))
        .respond(
            page(2),
            """
                        {"features":[%s]}"""
                .formatted(feature(3, "Prądnik Czerwony")));

    DatasetSnapshot snapshot = importer.fetch(Dataset.DZIELNICE, LAYER);

    assertThat(snapshot.rowCount()).isEqualTo(3);
    assertThat(snapshot.declaredRows()).isEqualTo(3);
    assertThat(snapshot.stateDate()).isNull();
    assertThat(snapshot.completenessCheck()).contains("stron: 2");
    assertThat(snapshot.data().get(2).path("attributes").path("nazwa").asString())
        .isEqualTo("Prądnik Czerwony");
    assertThat(snapshot.sourceUrl()).contains("outSR=2180");
  }

  @Test
  void failsWhenFewerFeaturesThanDeclared() {
    fetcher
        .respond(COUNT, "{\"count\":18}")
        .respond(page(0), "{\"features\":[%s]}".formatted(feature(1, "Stare Miasto")));

    assertThatThrownBy(() -> importer.fetch(Dataset.DZIELNICE, LAYER))
        .isInstanceOf(DataImportException.class)
        .hasMessageContaining("pobrano 1 obiektów, serwer deklaruje 18");
  }

  @Test
  void failsWhenServerReturnsError() {
    fetcher.respond(COUNT, "{\"error\":{\"code\":400,\"message\":\"Invalid query\"}}");

    assertThatThrownBy(() -> importer.fetch(Dataset.DZIELNICE, LAYER))
        .hasMessageContaining("Błąd serwera MSIP");
  }

  private static String page(int offset) {
    return "https://msip.test/MapServer/0/query?where=1%3D1&outFields=id_dzielni,nazwa"
        + "&outSR=2180&orderByFields=id_dzielni&resultOffset="
        + offset
        + "&f=json";
  }

  private static String feature(int id, String name) {
    return """
        {"attributes":{"id_dzielni":%d,"nazwa":"%s"},"geometry":{"rings":[[[0,0],[1,0],[0,1],[0,0]]]}}"""
        .formatted(id, name);
  }
}
