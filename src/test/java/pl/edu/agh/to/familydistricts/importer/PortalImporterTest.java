package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PortalImporterTest {

  private static final String KLUBY_API =
      "https://api.um.krakow.pl/opendata-zdrowie-kluby-dzieciece/v1/";
  private static final String KLUBY_DATA = KLUBY_API + "kluby-dzieciece?$first=100000";
  private static final String KLUBY_METADATA = KLUBY_API + "metadata";
  private static final String KLUBY_PAGE =
      "https://otwartedane.um.krakow.pl/zbiory-danych/kluby-dzieciece-w-krakowie";

  private final FakeHttpFetcher fetcher = new FakeHttpFetcher();
  private final PortalImporter importer =
      new PortalImporter(fetcher, TestSupport.MAPPER, TestSupport.CLOCK);

  @Test
  void importsSavedKidsClubsResponse() {
    fetcher
        .respondWithResource(KLUBY_METADATA, "kluby-dzieciece-metadata.json")
        .respondWithResource(KLUBY_DATA, "kluby-dzieciece-data.json")
        .respondWithResource(KLUBY_PAGE, "kluby-dzieciece-page.html");

    DatasetSnapshot snapshot = fetchKidsClubs();

    assertThat(snapshot.rowCount()).isEqualTo(21);
    assertThat(snapshot.declaredRows()).isEqualTo(21);
    assertThat(snapshot.stateDate()).isEqualTo(LocalDate.of(2026, 7, 22));
    assertThat(snapshot.sourceUrl()).isEqualTo(KLUBY_DATA);
    assertThat(snapshot.fetchedAt()).isEqualTo(TestSupport.NOW);
    assertThat(snapshot.data().get(0).path("Nazwa").asString())
        .isEqualTo("Klub Malucha \"Tup-Tup\"");
  }

  @Test
  void failsWhenPortalReturnsFewerRowsThanDeclared() {
    fetcher
        .respondWithResource(KLUBY_METADATA, "kluby-dzieciece-metadata.json")
        .respond(
            KLUBY_DATA,
            """
                        {"value":[{"Lp":1.0}]}""");

    assertThatThrownBy(this::fetchKidsClubs)
        .isInstanceOf(DataImportException.class)
        .hasMessageContaining("pobrano 1 wierszy, portal deklaruje 21");
  }

  @Test
  void failsWhenResponseHasNoValueArray() {
    fetcher
        .respondWithResource(KLUBY_METADATA, "kluby-dzieciece-metadata.json")
        .respond(KLUBY_DATA, "{}");

    assertThatThrownBy(this::fetchKidsClubs).hasMessageContaining("'value'");
  }

  @Test
  void failsWhenMetadataDoesNotDescribeTable() {
    fetcher.respond(
        KLUBY_METADATA,
        """
                {"value":[{"object_name":"Inna_tabela","number_of_rows":5}]}""");

    assertThatThrownBy(this::fetchKidsClubs).hasMessageContaining("Brak tabeli kluby-dzieciece");
  }

  @Test
  void failsWhenDescriptionHasNoStateDate() {
    fetcher
        .respondWithResource(KLUBY_METADATA, "kluby-dzieciece-metadata.json")
        .respondWithResource(KLUBY_DATA, "kluby-dzieciece-data.json")
        .respond(KLUBY_PAGE, "<p>Opis bez daty</p>");

    assertThatThrownBy(this::fetchKidsClubs).hasMessageContaining("Brak daty stanu");
  }

  @Test
  void takesResidentsStateDateFromTableNameWithoutReadingPage() {
    String api = "https://api.um.krakow.pl/opendata-mieszkancy-pobyt-staly/v1/";
    fetcher
        .respond(
            api + "metadata",
            """
                        {"value":[
                          {"object_name":"Zameldowani_na_pobyt_staly_KM_31_12_2024","number_of_rows":36},
                          {"object_name":"Zameldowani_na_pobyt_staly_31_12_2024","number_of_rows":2}]}""")
        .respond(
            api + "zameldowani-na-pobyt-staly-31-12-2024?$first=100000",
            """
                        {"value":[
                          {"Nr_Dzielnicy":1.0,"Płeć":"K","Rok_Urodzenia":2024,"Liczba_osób":50},
                          {"Nr_Dzielnicy":1.0,"Płeć":"M","Rok_Urodzenia":2024,"Liczba_osób":48}]}""");

    PortalTable table = (PortalTable) Dataset.MIESZKANCY_2024.source();
    DatasetSnapshot snapshot = importer.fetch(Dataset.MIESZKANCY_2024, table);

    assertThat(snapshot.stateDate()).isEqualTo(LocalDate.of(2024, 12, 31));
    assertThat(snapshot.rowCount()).isEqualTo(2);
  }

  private DatasetSnapshot fetchKidsClubs() {
    return importer.fetch(Dataset.KLUBY_DZIECIECE, (PortalTable) Dataset.KLUBY_DZIECIECE.source());
  }
}
