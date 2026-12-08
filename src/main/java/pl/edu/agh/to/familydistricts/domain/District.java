package pl.edu.agh.to.familydistricts.domain;

import java.util.Arrays;
import java.util.Locale;

/**
 * 18 dzielnic Krakowa. Nazwa stałej to numer rzymski dzielnicy, pod którym występuje w plikach
 * wynikowych; nazwy dzielnic pochodzą z warstwy dzielnic MSIP.
 */
public enum District {
  I(1, "Stare Miasto"),
  II(2, "Grzegórzki"),
  III(3, "Prądnik Czerwony"),
  IV(4, "Prądnik Biały"),
  V(5, "Krowodrza"),
  VI(6, "Bronowice"),
  VII(7, "Zwierzyniec"),
  VIII(8, "Dębniki"),
  IX(9, "Łagiewniki-Borek Fałęcki"),
  X(10, "Swoszowice"),
  XI(11, "Podgórze Duchackie"),
  XII(12, "Bieżanów-Prokocim"),
  XIII(13, "Podgórze"),
  XIV(14, "Czyżyny"),
  XV(15, "Mistrzejowice"),
  XVI(16, "Bieńczyce"),
  XVII(17, "Wzgórza Krzesławickie"),
  XVIII(18, "Nowa Huta");

  private final int number;
  private final String districtName;

  District(int number, String districtName) {
    this.number = number;
    this.districtName = districtName;
  }

  public int number() {
    return number;
  }

  public String districtName() {
    return districtName;
  }

  public static District fromNumber(int number) {
    return Arrays.stream(values())
        .filter(district -> district.number == number)
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("nie ma dzielnicy o numerze " + number));
  }

  public static District fromRoman(String roman) {
    return Arrays.stream(values())
        .filter(district -> district.name().equalsIgnoreCase(roman.strip()))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("nie ma dzielnicy o numerze " + roman));
  }

  /**
   * Czy podpis ze źródła oznacza tę dzielnicę. Pomija wielkość liter, spacje wokół łącznika i
   * przedrostek „Dzielnica”, np. {@code Dzielnica IX Łagiewniki - Borek Fałęcki}.
   */
  public boolean matchesLabel(String label) {
    return normalizeLabel(label).equals(normalizeLabel(name() + " " + districtName));
  }

  private static String normalizeLabel(String label) {
    return label
        .strip()
        .replaceFirst("(?i)^dzielnica\\s+", "")
        .replaceAll("\\s*-\\s*", "-")
        .replaceAll("\\s+", " ")
        .toLowerCase(Locale.ROOT);
  }
}
