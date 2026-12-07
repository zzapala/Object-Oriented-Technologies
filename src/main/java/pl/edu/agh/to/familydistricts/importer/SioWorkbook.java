package pl.edu.agh.to.familydistricts.importer;

public record SioWorkbook(long resourceId) implements DatasetSource {

  @Override
  public String cacheDirectory() {
    return "sio";
  }
}
