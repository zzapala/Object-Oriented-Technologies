package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import pl.edu.agh.to.familydistricts.domain.Address;
import pl.edu.agh.to.familydistricts.domain.KindergartenType;
import pl.edu.agh.to.familydistricts.domain.KindergartenYear;
import pl.edu.agh.to.familydistricts.domain.Publicness;
import pl.edu.agh.to.familydistricts.domain.Rspo;

/** Przedszkole odczytane z jednego wiersza SIO, czyli z jednego roku szkolnego. */
record KindergartenEntry(
    Rspo rspo,
    String name,
    KindergartenType type,
    Publicness publicness,
    boolean special,
    Address address,
    KindergartenYear year) {}
