package pl.edu.agh.to.familydistricts.importer;

/** W cache importu nie ma surowego zbioru, którego potrzebuje kolejny etap. */
public class MissingDatasetException extends RuntimeException {

  public MissingDatasetException(Dataset dataset) {
    super("Brak surowego zbioru " + dataset + " w cache importu; najpierw uruchom import");
  }
}
