package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;

/** Przedszkole odczytane z jednego wiersza SIO, czyli z jednego roku szkolnego. */
record KindergartenEntry(
    String rspo,
    String name,
    KindergartenType type,
    boolean publicFacility,
    boolean special,
    Address address,
    KindergartenYear year) {}
