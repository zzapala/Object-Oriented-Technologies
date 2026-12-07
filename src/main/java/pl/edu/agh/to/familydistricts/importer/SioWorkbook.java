package pl.edu.agh.to.familydistricts.importer;

/**
 * @param resourceId identyfikator zasobu na dane.gov.pl
 */
public record SioWorkbook(long resourceId) implements DatasetSource {

  @Override
  public String cacheDirectory() {
    return "sio";
  }
}
