package pl.edu.agh.to.familydistricts.importer;

/**
 * @param layerUrl adres warstwy, bez {@code /query}
 * @param outFields pola atrybutów do pobrania, oddzielone przecinkami
 */
public record MsipLayer(String layerUrl, String outFields) implements DatasetSource {

  @Override
  public String cacheDirectory() {
    return "msip";
  }
}
