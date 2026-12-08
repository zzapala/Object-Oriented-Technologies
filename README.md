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

Aplikacja pobiera 11 zbiorów, zapisuje je w `data/raw/` i wypisuje tabelę z wynikiem importu.
Kolejne uruchomienia czytają dane z `data/raw/` i nie odpytują usług. Ponowne pobranie wymusza:

```bash
./gradlew bootRun --args='--family-districts.import.refresh=true'
```

| Zbiór | Źródło | Sprawdzenie kompletności | Data stanu |
|---|---|---|---|
| Kluby dziecięce, żłobki (3 tabele), parki | API portalu UMK (`$first=100000`) | liczba wierszy = `number_of_rows` z `/v1/metadata` | „Stan na …” z opisu zbioru; dla parków „Data aktualizacji” |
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
| `parki.json` | parki miejskie | jeden park z listą dzielnic |

Każdy plik zawiera rekordy, listę surowych zbiorów, z których powstał, i uwagi do rekordów
(np. powtórzony wiersz albo kod pocztowy spoza Krakowa). Przetwarzanie wyłącza:

```bash
./gradlew bootRun --args='--family-districts.preprocessing.run-on-startup=false'
```

Format plików, zasady czyszczenia danych, budowę kodu i diagramy przepływu opisuje
[docs/preprocessing.md](docs/preprocessing.md).


## Przypisanie do dzielnic

Pakiet `assignment`. Granice 18 dzielnic pochodzą z MSIP (`outSR=2180`), a współrzędne placówek z geokodera UUG (też EPSG:2180, `x` na wschód, `y` na północ), więc nie trzeba przeliczać układów.

- **Placówki** (żłobki, kluby dziecięce, przedszkola) przypisujemy po współrzędnych. Przynależność punktu do dzielnicy sprawdza algorytm *ray casting*: z punktu prowadzimy poziomą półprostą w prawo i liczymy przecięcia z krawędziami granicy. Nieparzysta liczba przecięć oznacza punkt wewnątrz. Liczymy po wszystkich pierścieniach granicy naraz (reguła even-odd), więc działa to też dla dzielnic wieloczęściowych i z dziurami. Przed liczeniem krawędzi sprawdzamy prostokąt ograniczający.
- **Parki** nie mają współrzędnych, tylko listę numerów rzymskich dzielnic (preprocessing wyciąga ją z pola `Dzielnica`, np. `I, II, VII, VIII, XIII`). Park leżący w kilku dzielnicach dzieli powierzchnię **po równo** między nie (np. Bulwary Wisły, 42,05 ha, dają po 8,41 ha dzielnicom I, II, VII, VIII i XIII). Źródło nie podaje geometrii parku, a podział równy zachowuje sumę powierzchni.
- **Mieszkańcy** mają w danych numer dzielnicy (`Nr_Dzielnicy`).

Rekordy, których nie da się przypisać, nie są przyciągane do najbliższej dzielnicy. Trafiają do raportu z podkategorią i szczegółem:

| Podkategoria | Kiedy |
|---|---|
| `NO_COORDINATES` | adres nie został zgeokodowany (brak punktu) |
| `OUTSIDE_DISTRICTS` | punkt leży poza granicami wszystkich 18 dzielnic |
| `UNKNOWN_DISTRICT` | pole z dzielnicą (parki, mieszkańcy) nie wskazuje żadnej z 18 dzielnic |

Suma rekordów przypisanych i nieprzypisanych zawsze równa się liczbie rekordów wejściowych.

## Podsumowanie importu

Pakiet `report`, oddzielony od `assignment`. `ImportSummaryPrinter` dostaje wyniki przypisania i wypisuje w terminalu:

- wiersz dla każdej z 18 dzielnic: przedszkola, żłobki, kluby, miejsca w żłobkach i klubach, parki i ich powierzchnia, dzieci 0–2 i 3–6, a pod nimi wiersz zbiorczy,
- rekordy nieprzypisane z każdego zbioru, w podkategoriach i z listą rekordów,
- kontrolę: w dzielnicach + nieprzypisane = zaimportowane.

Park leżący w kilku dzielnicach liczy się w wierszu każdej z nich, dlatego kontrola liczby parków liczy różne parki. Rekordy z importu muszą implementować `HasPlaces` (żłobki i kluby: liczba miejsc) i `ResidentGroup` (mieszkańcy: numer dzielnicy oraz liczba dzieci 0–2 i 3–6, policzona w preprocessingu).

Podsumowanie wypisuje się w tym samym `./gradlew bootRun`, po imporcie i przetwarzaniu. Oprócz
`data/processed/` potrzebuje:

- `data/uug.json`: wyników geokodowania adresów (UUG) od prowadzącego; placówki w `processed`
  mają tylko adres, a współrzędne dołączamy z tego pliku,
- `data/msip/dzielnice.json`: granic dzielnic, pobieranych z MSIP przy pierwszym uruchomieniu.

Mieszkańców bierzemy z najnowszego dnia stanu. Wypisywanie podsumowania wyłącza:

```bash
./gradlew bootRun --args='--family-districts.summary.run-on-startup=false'
```
