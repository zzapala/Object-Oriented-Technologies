package pl.edu.agh.to.familydistricts.importer;

import java.net.URI;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestClientHttpFetcher implements HttpFetcher {

  private final RestClient restClient;

  public RestClientHttpFetcher(RestClient.Builder builder) {
    this.restClient = builder.build();
  }

  @Override
  public String fetchText(URI uri) {
    return requireBody(restClient.get().uri(uri).retrieve().body(String.class), uri);
  }

  @Override
  public byte[] fetchBytes(URI uri) {
    return requireBody(restClient.get().uri(uri).retrieve().body(byte[].class), uri);
  }

  private static <T> T requireBody(T body, URI uri) {
    if (body == null) {
      throw new DataImportException("Pusta odpowiedź z " + uri);
    }
    return body;
  }
}
