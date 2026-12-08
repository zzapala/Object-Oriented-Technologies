package pl.edu.agh.to.familydistricts.importer;

import java.util.Locale;

public enum Dataset {
  KLUBY_DZIECIECE(
      new PortalTable(
          "opendata-zdrowie-kluby-dzieciece", "kluby-dzieciece", "kluby-dzieciece-w-krakowie")),
  ZLOBKI_SAMORZADOWE(
      new PortalTable(
          "opendata-zdrowie-zlobki-samorzadowe",
          "zlobki-samorzadowe",
          "zlobki-samorzadowe-w-krakowie")),
  ZLOBKI_PRYWATNE(
      new PortalTable(
          "opendata-zdrowie-zlobki-prywatne", "zlobki-prywatne", "zlobki-prywatne-w-krakowie")),
  ZLOBKI_NA_ZLECENIE_GMINY(
      new PortalTable(
          "opendata-zdrowie-zlobki-gmk",
          "zlobki-zlecenie-gmk",
          "zlobki-niesamorzadowe-prowadzone-na-zlecenie-gminy-miejskiej-krakow")),
  PARKI(
      new PortalTable(
          "opendata-srodowisko-parki-miejskie",
          "parki-miejskie-powierzchnia",
          "parki-miejskie-w-krakowie")),
  PARKI_KIESZONKOWE(
      new PortalTable(
          "opendata-srodowisko-parki-kieszonkowe",
          "parki-kieszonkowe-powierzchnia",
          "parki-kieszonkowe-w-krakowie")),
  MIESZKANCY_2023(residents("31-12-2023")),
  MIESZKANCY_2024(residents("31-12-2024")),
  MIESZKANCY_2025(residents("31-12-2025")),
  PRZEDSZKOLA_2024_25(new SioWorkbook(1_593_404)),
  PRZEDSZKOLA_2025_26(new SioWorkbook(2_318_970)),
  DZIELNICE(
      new MsipLayer(
          "https://msip.um.krakow.pl/arcgis/rest/services/Obserwatorium/Dzielnice/MapServer/0",
          "id_dzielni,nr_dzielni,nazwa"));

  private final DatasetSource source;

  Dataset(DatasetSource source) {
    this.source = source;
  }

  public DatasetSource source() {
    return source;
  }

  /** Nazwa zbioru używana w nazwach plików, np. {@code zlobki-prywatne}. */
  public String fileSlug() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  private static PortalTable residents(String stateDate) {
    return new PortalTable(
        "opendata-mieszkancy-pobyt-staly",
        "zameldowani-na-pobyt-staly-" + stateDate,
        "mieszkancy-zameldowani-na-pobyt-staly");
  }
}
