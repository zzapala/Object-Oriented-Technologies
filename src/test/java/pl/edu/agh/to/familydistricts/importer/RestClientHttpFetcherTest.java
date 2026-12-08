package pl.edu.agh.to.familydistricts.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RestClientHttpFetcherTest {

  private static final URI URI_WITH_DOLLAR =
      URI.create("https://api.um.krakow.pl/opendata-test/v1/tabela?$first=100000");

  private final RestClient.Builder builder = RestClient.builder();
  private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
  private final RestClientHttpFetcher fetcher = new RestClientHttpFetcher(builder);

  @Test
  void fetchesTextWithoutReEncodingQuery() {
    server
        .expect(requestTo(URI_WITH_DOLLAR))
        .andRespond(withSuccess("{\"value\":[]}", MediaType.APPLICATION_JSON));

    assertThat(fetcher.fetchText(URI_WITH_DOLLAR)).isEqualTo("{\"value\":[]}");
    server.verify();
  }

  @Test
  void fetchesBytes() {
    byte[] body = {1, 2, 3};
    server
        .expect(requestTo(URI_WITH_DOLLAR))
        .andRespond(withSuccess(body, MediaType.APPLICATION_OCTET_STREAM));

    assertThat(fetcher.fetchBytes(URI_WITH_DOLLAR)).containsExactly(1, 2, 3);
  }

  @Test
  void failsOnEmptyBody() {
    server.expect(requestTo(URI_WITH_DOLLAR)).andRespond(withSuccess());

    assertThatThrownBy(() -> fetcher.fetchText(URI_WITH_DOLLAR))
        .isInstanceOf(DataImportException.class)
        .hasMessageContaining("Pusta odpowiedź");
  }
}
