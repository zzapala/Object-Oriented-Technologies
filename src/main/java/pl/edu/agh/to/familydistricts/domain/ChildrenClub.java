package pl.edu.agh.to.familydistricts.domain;

public record ChildrenClub(String name, Address address, int places) {

  public ChildrenClub {
    FacilityValidation.requireValid(name, address, places);
  }
}
