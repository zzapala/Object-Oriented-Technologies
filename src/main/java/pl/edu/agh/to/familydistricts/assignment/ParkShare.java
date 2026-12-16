package pl.edu.agh.to.familydistricts.assignment;

import pl.edu.agh.to.familydistricts.domain.District;
import pl.edu.agh.to.familydistricts.domain.Park;

/**
 * Część parku przypadająca na jedną dzielnicę.
 *
 * @param areaHa powierzchnia przypisana tej dzielnicy, w hektarach
 */
public record ParkShare(Park park, District district, double areaHa) {}
