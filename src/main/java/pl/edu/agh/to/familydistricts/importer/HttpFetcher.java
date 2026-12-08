package pl.edu.agh.to.familydistricts.importer;

import java.net.URI;

public interface HttpFetcher {

  String fetchText(URI uri);

  byte[] fetchBytes(URI uri);
}
