package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class SioImporterTest {

  private static final String RESOURCE_URI = "https://api.dane.gov.pl/1.4/resources/1593404";
  private static final String FILE_URI = "https://api.dane.gov.pl/media/resources/test/sio.xlsx";
  private static final List<String> HEADER =
      List.of(
          "Powiat",
          "RSPO",
          "NazwaPlacowki",
          "Ulica",
          "nrDomu",
          "nrLokalu",
          "kodPocztowy",
          "Miejscowosc",
          "telefon",
          "email",
          "www",
          "TypPodmiotu",
          "SpecyfikaSzkoly",
          "Publicznosc",
          "org_prow",
          "lb_miejsc",
          "lb_oddzialow",
          "lb_ucz_ogolem",
          "2 lata ogółem",
          "3 lata ogółem",
          "4 lata ogółem",
          "5 lat ogółem",
          "6 lat ogółem",
          "7 lat ogółem",
          "8 lat ogółem",
          "9 lat ogółem");

  private final FakeHttpFetcher fetcher = new FakeHttpFetcher();
  private final SioImporter importer =
      new SioImporter(fetcher, TestSupport.MAPPER, TestSupport.CLOCK);

  @Test
  void keepsOnlyKrakowRowsAndWhitelistedColumns() {
    byte[] file =
        workbook(
            HEADER,
            row("m. Kraków", "278507", "Przedszkole Tulisie", "ul. Grażyny", "35", "1", ""),
            row("krakowski", "106740", "Przedszkole w Rybnej", "ul. Dolna", "100", "2", "4"),
            row("m. Kraków", "12345", "Przedszkole nr 1", "os. Kolorowe", "75", "3", "20"));
    serve(file, file.length);

    DatasetSnapshot snapshot = fetch();

    assertThat(snapshot.rowCount()).isEqualTo(2);
    assertThat(snapshot.stateDate()).isEqualTo(LocalDate.of(2024, 9, 30));
    assertThat(snapshot.schoolYear()).isEqualTo("2024/25");
    assertThat(snapshot.declaredRows()).isNull();
    JsonNode first = snapshot.data().get(0);
    assertThat(first.path("RSPO").asString()).isEqualTo("278507");
    assertThat(first.path("Ulica").asString()).isEqualTo("ul. Grażyny");
    assertThat(first.path("lb_miejsc").asInt()).isEqualTo(35);
    assertThat(first.path("3 lata ogółem").isNull()).isTrue();
    assertThat(first.has("telefon")).isFalse();
    assertThat(first.has("email")).isFalse();
    assertThat(first.has("www")).isFalse();
    assertThat(first.has("org_prow")).isFalse();
    assertThat(first.has("Powiat")).isFalse();
  }

  @Test
  void failsWhenDownloadedFileIsTruncated() {
    byte[] file = workbook(HEADER, row("m. Kraków", "1", "P", "ul. A", "1", "1", "1"));
    serve(file, file.length + 1L);

    assertThatThrownBy(this::fetch).hasMessageContaining("portal deklaruje");
  }

  @Test
  void failsWhenRequiredColumnIsMissing() {
    List<String> header = new ArrayList<>(HEADER);
    header.remove("lb_miejsc");
    byte[] file = workbook(header);
    serve(file, file.length);

    assertThatThrownBy(this::fetch).hasMessageContaining("brakuje kolumn: [lb_miejsc]");
  }

  @Test
  void failsWhenKrakowRowHasNoRspo() {
    byte[] file = workbook(HEADER, row("m. Kraków", "", "Bez numeru", "ul. A", "1", "1", "1"));
    serve(file, file.length);

    assertThatThrownBy(this::fetch).hasMessageContaining("nie ma numeru RSPO");
  }

  @Test
  void failsWhenNumberColumnIsNotAnInteger() {
    byte[] file = workbook(HEADER, row("m. Kraków", "1", "P", "ul. A", "dużo", "1", "1"));
    serve(file, file.length);

    assertThatThrownBy(this::fetch).hasMessageContaining("nie jest liczbą całkowitą");
  }

  @Test
  void failsWhenThereAreNoKrakowRows() {
    byte[] file = workbook(HEADER, row("krakowski", "1", "P", "ul. A", "1", "1", "1"));
    serve(file, file.length);

    assertThatThrownBy(this::fetch).hasMessageContaining("nie zawiera placówek");
  }

  @Test
  void failsWhenFileIsNotAWorkbook() {
    byte[] file = "to nie jest xlsx".getBytes(StandardCharsets.UTF_8);
    serve(file, file.length);

    assertThatThrownBy(this::fetch).hasMessageContaining("Nie można odczytać pliku XLSX");
  }

  @Test
  void failsWhenResourceHasNoFileLink() {
    fetcher.respond(
        RESOURCE_URI,
        """
                {"data":{"attributes":{"title":"(2024/2025)","description":"Stan na 30 września 2024."}}}""");

    assertThatThrownBy(this::fetch).hasMessageContaining("brak adresu pliku");
  }

  private DatasetSnapshot fetch() {
    return importer.fetch(
        Dataset.PRZEDSZKOLA_2024_25, (SioWorkbook) Dataset.PRZEDSZKOLA_2024_25.source());
  }

  private void serve(byte[] file, long declaredSize) {
    fetcher
        .respond(
            RESOURCE_URI,
            """
                        {"data":{"attributes":{
                          "title":"Placówki wychowania przedszkolnego (2024/2025)",
                          "description":"<p>Dane obejmują informacje teleadresowe.</p><p>Stan na 30 września 2024.</p>",
                          "link":"%s",
                          "file_size":%d}}}"""
                .formatted(FILE_URI, declaredSize))
        .respond(FILE_URI, file);
  }

  /** Wiersz arkusza: powiat, RSPO, nazwa, ulica, miejsca, oddziały, dzieci 3-letnie. */
  private static List<String> row(
      String district,
      String rspo,
      String name,
      String street,
      String places,
      String groups,
      String threeYearOlds) {
    List<String> row = new ArrayList<>();
    for (String column : HEADER) {
      row.add(
          switch (column) {
            case "Powiat" -> district;
            case "RSPO" -> rspo;
            case "NazwaPlacowki" -> name;
            case "Ulica" -> street;
            case "lb_miejsc" -> places;
            case "lb_oddzialow" -> groups;
            case "3 lata ogółem" -> threeYearOlds;
            case "telefon" -> "+48 600 000 000";
            case "email" -> "kontakt@przedszkole.test";
            default -> "";
          });
    }
    return row;
  }

  @SafeVarargs
  private static byte[] workbook(List<String> header, List<String>... rows) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (Workbook workbook = new Workbook(out, "test", "1.0")) {
      Worksheet sheet = workbook.newWorksheet("Arkusz1");
      for (int c = 0; c < header.size(); c++) {
        sheet.value(0, c, header.get(c));
      }
      for (int r = 0; r < rows.length; r++) {
        for (int c = 0; c < rows[r].size(); c++) {
          String value = rows[r].get(c);
          if (!value.isEmpty()) {
            sheet.value(r + 1, c, value);
          }
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return out.toByteArray();
  }
}
