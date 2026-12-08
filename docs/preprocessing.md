# Przetwarzanie danych

Szczegóły etapu przetwarzania: jak wyglądają pliki w `data/processed/`, jak czyścimy dane i jak
jest zbudowany kod. Uruchomienie i lista plików są w [README](../README.md#przetwarzanie-danych).

## Format plików

Każdy plik ma postać:

```json
{
  "sources": [{"dataset": "ZLOBKI_PRYWATNE", "sourceUrl": "...", "stateDate": "2026-07-22", "schoolYear": null}],
  "records": [ ... ],
  "issues": [{"record": "Żłobek Niepubliczny \"Hutniczek\" (Żaglowa 13B)", "description": "powtórzony wiersz z identycznymi danymi; pominięto go"}]
}
```

`sources` mówi, z których surowych zbiorów i z jakiego dnia stanu pochodzą dane. `issues` to
uwagi do rekordów. Rekord z uwagą zostaje w pliku, chyba że opis mówi, że go pominięto.
Dzielnice zapisujemy numerem rzymskim (`"IX"`), tak jak w nazwach dzielnic Krakowa.

## Adresy

Adresy placówek z SIO i z portalu UMK mają po przetworzeniu jedną postać (`street`, `building`,
`unit`, `postalCode`, `city`), gotową do geokodowania:

- ulica bez przedrostka `ul.`; `os.`, `al.` i `pl.` zamienione na pełne słowo, jak w danych
  portalu (`os. Osiedle Avia` → `Osiedle Avia`);
- numer budynku bez spacji przed literą i z wielką literą (`14 a` → `14A`); numer lokalu
  wydzielony z numeru budynku (`3/LU1` → `3` i `LU1`) i z pola ulicy (`Barska 69/U6`);
- części osiedli w Nowej Hucie jak w SIO: `Osiedle Centrum` z numerem `E14` → `Osiedle Centrum E`,
  budynek `14`;
- miejscowość bez dawnej dzielnicy z SIO (`Kraków-Podgórze` → `Kraków`);
- bez spacji na brzegach, podwójnych i twardych spacji.

Kodów pocztowych nie poprawiamy. Kod spoza Krakowa (inny niż 30-xxx i 31-xxx) dostaje uwagę.

## Zasady dla poszczególnych zbiorów

- **Przedszkola.** Lata szkolne łączymy po numerze RSPO. Nazwa, adres, typ placówki, publiczność i
  specyfika pochodzą z najnowszego roku, w którym placówka występuje. W pliku są wszystkie typy z
  SIO: przedszkola, oddziały przedszkolne w szkołach podstawowych i punkty przedszkolne (pole
  `type`). Uwagi dostają placówki obecne tylko w jednym roku, placówki, które zmieniły ulicę albo
  numer budynku, lata z większą liczbą dzieci niż miejsc i lata, w których dzieci według wieku nie
  sumują się do liczby dzieci.
- **Żłobki i kluby dziecięce.** Wiersz powtórzony z identycznymi danymi pomijamy z uwagą. Dlatego
  `zlobki.json` ma 309 żłobków i 12 912 miejsc, a portal 310 i 12 960 (podwójny wpis żłobka
  „Hutniczek”). Wiersze z tą samą nazwą i innym lokalem to osobne placówki.
- **Mieszkańcy.** Wiek to rok stanu minus rok urodzenia, czyli wiek ukończony 31 grudnia. Obie płcie
  sumujemy. `byAge` zawiera każdy wiek od 0 do najstarszego mieszkańca dzielnicy, `total` to suma.
  Grupy wiekowe (np. 0–2 i 3–6) liczy się z `byAge`.
- **Parki.** Kolumna z dzielnicą zamienia się w listę numerów rzymskich (`"I, II, VII, VIII, XIII"`
  → `["I", "II", "VII", "VIII", "XIII"]`). Jeśli nazwa dzielnicy nie pasuje do numeru, decyduje
  numer, a park dostaje uwagę. Podziału powierzchni parku leżącego w kilku dzielnicach nie robimy
  na tym etapie.

Wiersz, którego nie da się odczytać (brak wymaganej wartości, nieznany typ, nieznana dzielnica),
jest pomijany z uwagą, a reszta zbioru przetwarza się dalej. Przetwarzanie przerywa się tylko przy
problemie z całym zbiorem: gdy brakuje surowego pliku (trzeba najpierw uruchomić import) albo gdy
zbiór nie ma daty stanu lub roku szkolnego, potrzebnych do jego przetworzenia.

## Budowa kodu

Każdy plik wynikowy ma własną implementację `DatasetPreprocessor` (wzorzec Strategy):
`KindergartenPreprocessor`, `NurseryPreprocessor`, `ChildrenClubPreprocessor`,
`ResidentsPreprocessor` i `ParkPreprocessor`. `PreprocessingService` dostaje je wszystkie od
Springa, wczytuje dla każdej jej surowe zbiory i zapisuje wynik. Nowy plik wynikowy to nowa
implementacja, bez zmian w serwisie. Uwagi zbiera obiekt `Issues` (wzorzec Notification), a
kontrole przedszkoli to osobne metody w `KindergartenChecks`, uruchamiane przez interfejs
`KindergartenCheck`.

Cały przepływ, od surowych zbiorów do plików wynikowych:

```mermaid
flowchart LR
    subgraph raw["data/raw/ (wynik importu)"]
        sio["przedszkola 2024/25, 2025/26"]
        zl["żłobki: 3 tabele"]
        kl["kluby dziecięce"]
        mi["mieszkańcy 2023–2025"]
        pa["parki miejskie, kieszonkowe"]
    end

    store["RawDataStore<br/>plik → DatasetSnapshot"]
    service["PreprocessingService<br/>dla każdej strategii:<br/>inputs() → process() → zapis"]

    subgraph strategies["DatasetPreprocessor (Strategy)"]
        K["KindergartenPreprocessor<br/>łączy lata po RSPO"]
        N["NurseryPreprocessor<br/>3 tabele + rodzaj"]
        C["ChildrenClubPreprocessor"]
        R["ResidentsPreprocessor<br/>sumuje do dzielnica × wiek"]
        P["ParkPreprocessor<br/>lista dzielnic"]
    end

    writer["ProcessedDataWriter"]

    subgraph out["data/processed/"]
        o1["przedszkola.json"]
        o2["zlobki.json"]
        o3["kluby-dzieciece.json"]
        o4["mieszkancy.json"]
        o5["parki.json"]
    end

    raw --> store --> service --> strategies
    strategies -- "ProcessedDataset<br/>sources + records + issues" --> writer --> out
```

Droga jednego wiersza wewnątrz strategii:

```mermaid
flowchart LR
    row["wiersz JSON<br/>z DatasetSnapshot"] --> rr["RawRow<br/>kolumny bez spacji,<br/>15.0 → 15"]
    rr --> parse{"da się<br/>odczytać?"}
    parse -- nie --> skip["Issues.skippedRow<br/>wiersz pominięty"]
    parse -- tak --> addr["AddressNormalizer<br/>(placówki)"]
    addr --> rec["rekord domenowy<br/>Kindergarten, Nursery,<br/>ChildrenClub, Park,<br/>DistrictPopulation"]
    rec --> checks["kontrole<br/>KindergartenChecks,<br/>kod pocztowy, duplikaty"]
    checks -- problem --> note["Issues.add<br/>rekord zostaje"]
    checks --> ds["ProcessedDataset"]
    note --> ds
```

Klasy pomocnicze używane przez strategie:

| Klasa | Rola |
|---|---|
| `RawRow` | odczyt jednego surowego wiersza |
| `AddressNormalizer` | ujednolicenie adresu |
| `PortalFacilityReader` | wspólny odczyt 4 tabel żłobków i klubów |
| `Issues` | zbieranie uwag |
| `PolishCollation` | polskie sortowanie |
