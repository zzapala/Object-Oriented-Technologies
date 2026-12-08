package pl.edu.agh.to.familydistricts.importer;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Zamiast sieci zwraca odpowiedzi przygotowane w teście. Nieznany adres kończy test błędem. */
class FakeHttpFetcher implements HttpFetcher {

  private final Map<URI, byte[]> responses = new HashMap<>();

  FakeHttpFetcher respond(String uri, String body) {
    return respond(uri, body.getBytes(StandardCharsets.UTF_8));
  }

  FakeHttpFetcher respond(String uri, byte[] body) {
    responses.put(URI.create(uri), body);
    return this;
  }

  FakeHttpFetcher respondWithResource(String uri, String resource) {
    try (InputStream in = getClass().getResourceAsStream("/importer/" + resource)) {
      if (in == null) {
        throw new IllegalArgumentException("Brak pliku testowego " + resource);
      }
      return respond(uri, in.readAllBytes());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public String fetchText(URI uri) {
    return new String(fetchBytes(uri), StandardCharsets.UTF_8);
  }

  @Override
  public byte[] fetchBytes(URI uri) {
    byte[] body = responses.get(uri);
    if (body == null) {
      throw new AssertionError("Nieoczekiwane zapytanie: " + uri);
    }
    return body;
  }
}
