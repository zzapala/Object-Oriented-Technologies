package pl.edu.agh.to.familydistricts.preprocessing.kindergarten;

import pl.edu.agh.to.familydistricts.preprocessing.Issues;

/**
 * Jedna kontrola danych przedszkola (wzorzec Strategy). Kontrola nie odrzuca rekordu, tylko
 * dopisuje uwagi.
 */
interface KindergartenCheck {

  void check(KindergartenHistory history, Issues issues);
}
