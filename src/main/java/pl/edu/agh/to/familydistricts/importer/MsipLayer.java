package pl.edu.agh.to.familydistricts.importer;

public record MsipLayer(String layerUrl, String outFields) implements DatasetSource {

  @Override
  public String cacheDirectory() {
    return "msip";
  }
}
