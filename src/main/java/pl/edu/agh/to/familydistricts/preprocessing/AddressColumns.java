package pl.edu.agh.to.familydistricts.preprocessing;

/** Nazwy kolumn z częściami adresu w surowym zbiorze. */
public record AddressColumns(
    String street, String building, String unit, String postalCode, String city) {}
