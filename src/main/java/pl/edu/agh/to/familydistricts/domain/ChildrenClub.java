package pl.edu.agh.to.familydistricts.domain;

public record ChildrenClub(String name, Address address, int places) implements Facility {

  public ChildrenClub {
    FacilityValidation.requireValid(name, address, places);
  }
}
