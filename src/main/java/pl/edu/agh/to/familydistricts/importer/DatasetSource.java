package pl.edu.agh.to.familydistricts.importer;

public sealed interface DatasetSource permits PortalTable, SioWorkbook, MsipLayer {

  String cacheDirectory();
}
