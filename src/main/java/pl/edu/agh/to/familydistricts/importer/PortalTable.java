package pl.edu.agh.to.familydistricts.importer;

/**
 * @param api nazwa API, np. {@code opendata-zdrowie-kluby-dzieciece}
 * @param table nazwa tabeli w API, np. {@code kluby-dzieciece}
 * @param pageSlug końcówka adresu strony zbioru, z której bierzemy datę stanu
 */
public record PortalTable(String api, String table, String pageSlug) implements DatasetSource {

  @Override
  public String cacheDirectory() {
    return "um";
  }
}
