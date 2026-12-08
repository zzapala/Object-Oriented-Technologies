Project for Object-Oriented Technologies.


## Contributors:
- Zuzanna Zapała
- Michał Dudek
- Michał Ołubiec
## Struktura pakietów

Pakiet bazowy: `pl.edu.agh.to.familydistricts`

| Pakiet | Zawartość |
|---|---|
| `importer` | Pobieranie zbiorów danych z API, lokalny cache, sprawdzanie kompletności |
| `preprocessing` | Czyszczenie i ujednolicanie surowych zbiorów, zapis 5 plików wynikowych |
| `domain` | Model domenowy: dzielnice, placówki, parki, mieszkańcy |
| `assignment` | Przypisywanie placówek i parków do dzielnic |
| `report` | Podsumowanie importu dla 18 dzielnic |


## Import danych

Uruchomienie:

```bash
./gradlew bootRun
```

Aplikacja pobiera 12 zbiorów, zapisuje je w `data/raw/` i wypisuje tabelę z wynikiem importu.
Kolejne uruchomienia czytają dane z `data/raw/` i nie odpytują usług. Ponowne pobranie wymusza:

```bash
./gradlew bootRun --args='--family-districts.import.refresh=true'
```

| Zbiór | Źródło | Sprawdzenie kompletności | Data stanu |
|---|---|---|---|
| Kluby dziecięce, żłobki (3 tabele), parki miejskie i kieszonkowe | API portalu UMK (`$first=100000`) | liczba wierszy = `number_of_rows` z `/v1/metadata` | „Stan na …” z opisu zbioru; dla parków „Data aktualizacji” |
| Mieszkańcy 2023–2025 | API portalu UMK | jw. | z nazwy tabeli (31.12 danego roku) |
| Przedszkola 2024/25 i 2025/26 | plik XLSX z SIO na dane.gov.pl | rozmiar pliku = `file_size` z API dane.gov.pl, wymagane kolumny w nagłówku, RSPO w każdym wierszu | „Stan na …” z opisu zasobu, rok szkolny z tytułu |
| Granice dzielnic | MSIP (ArcGIS, `outSR=2180`) | liczba obiektów = `returnCountOnly`, kolejne strony przy `exceededTransferLimit` | MSIP nie podaje daty, zapisujemy datę pobrania |

Każdy plik ma postać `data/raw/<źródło>/<zbiór>__<wersja>.json`, np.
`um/zlobki-prywatne__stan-2026-07-22.json` albo `sio/przedszkola-2024-25__rok-2024-25.json`.
Oprócz danych (`data`) plik zawiera adres źródła, datę stanu, rok szkolny, chwilę pobrania
i opis sprawdzenia kompletności. Pole `last_refresh` z metadanych API nie jest używane, bo
oznacza chwilę zapytania, a nie wytworzenia danych.

Z plików SIO zapisujemy tylko wiersze z powiatem „m. Kraków” i kolumny: RSPO, nazwę, adres,
typ placówki, specyfikę, publiczność, liczbę miejsc, oddziałów i dzieci według wieku. Dane
kontaktowe i organ prowadzący nie są odczytywane. Pobrany plik XLSX nie jest zapisywany na dysku.


## Przetwarzanie danych

Po imporcie, w tym samym `./gradlew bootRun`, aplikacja przetwarza surowe zbiory z `data/raw/`
i zapisuje 5 plików w `data/processed/`. Przetwarzanie nie łączy się z siecią i przy każdym
uruchomieniu tworzy pliki od nowa. Katalog `data/processed/` nie trafia do repozytorium.

| Plik | Surowe zbiory | Rekord |
|---|---|---|
| `przedszkola.json` | przedszkola SIO 2024/25 i 2025/26 | jedna placówka (RSPO) z danymi z każdego roku szkolnego |
| `zlobki.json` | żłobki samorządowe, prywatne i prowadzone na zlecenie gminy | jeden żłobek z rodzajem (`MUNICIPAL`, `PRIVATE`, `COMMISSIONED_BY_CITY`) |
| `kluby-dzieciece.json` | kluby dziecięce | jeden klub |
| `mieszkancy.json` | mieszkańcy 2023–2025 | jedna dzielnica w jednym dniu stanu, z liczbą mieszkańców według wieku |
| `parki.json` | parki miejskie i parki kieszonkowe | jeden park z rodzajem (`CITY_PARK`, `POCKET_PARK`) i listą dzielnic |

Każdy plik zawiera rekordy, listę surowych zbiorów, z których powstał, i uwagi do rekordów
(np. powtórzony wiersz albo kod pocztowy spoza Krakowa). Przetwarzanie wyłącza:

```bash
./gradlew bootRun --args='--family-districts.preprocessing.run-on-startup=false'
```

Format plików, zasady czyszczenia danych, budowę kodu i diagramy przepływu opisuje
[docs/preprocessing.md](docs/preprocessing.md).
