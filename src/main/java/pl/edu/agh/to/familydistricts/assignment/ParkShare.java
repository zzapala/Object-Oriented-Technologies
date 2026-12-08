package pl.edu.agh.to.familydistricts.assignment;

/**
 * Część parku przypadająca na jedną dzielnicę.
 *
 * @param park park źródłowy
 * @param district dzielnica
 * @param areaHa powierzchnia przypisana tej dzielnicy, w hektarach
 */
public record ParkShare<P extends MultiDistrictArea>(P park, District district, double areaHa) {}
