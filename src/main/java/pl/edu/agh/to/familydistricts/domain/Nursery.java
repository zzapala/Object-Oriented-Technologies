package pl.edu.agh.to.familydistricts.domain;

import java.util.Objects;

public record Nursery(String name, NurseryKind kind, Address address, int places)
    implements Facility {

  public Nursery {
    Objects.requireNonNull(kind, "kind");
    FacilityValidation.requireValid(name, address, places);
  }
}
