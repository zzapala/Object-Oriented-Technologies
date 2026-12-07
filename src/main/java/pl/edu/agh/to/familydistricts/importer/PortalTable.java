package pl.edu.agh.to.familydistricts.importer;

public record PortalTable(String api, String table, String pageSlug) implements DatasetSource {

  @Override
  public String cacheDirectory() {
    return "um";
  }
}
