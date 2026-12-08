package pl.edu.agh.to.familydistricts.domain;

import java.util.Objects;

public record Nursery(String name, NurseryKind kind, Address address, int places) {

  public Nursery {
    Objects.requireNonNull(kind, "kind");
    FacilityValidation.requireValid(name, address, places);
  }
}
