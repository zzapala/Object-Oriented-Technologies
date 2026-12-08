package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import pl.edu.agh.to.familydistricts.preprocessing.Issues;

/**
 * Jedna kontrola danych przedszkola (wzorzec Strategy); implementacje są w {@link
 * KindergartenChecks}. Kontrola nie odrzuca rekordu, tylko dopisuje uwagi.
 */
@FunctionalInterface
interface KindergartenCheck {

  void check(KindergartenHistory history, Issues issues);
}
