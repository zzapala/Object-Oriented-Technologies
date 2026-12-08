package pl.edu.agh.to.familydistricts.preprocessing;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/** Kolejność alfabetyczna według polskich reguł (ą po a, ł po l, ż na końcu). */
public final class PolishCollation {

  public static final Comparator<String> ORDER = Collator.getInstance(Locale.of("pl"))::compare;

  private PolishCollation() {}
}
