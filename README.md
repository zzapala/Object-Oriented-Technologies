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
| `domain` | Model domenowy: dzielnice, placówki, parki, mieszkańcy |
| `assignment` | Przypisywanie placówek i parków do dzielnic |
| `report` | Podsumowanie importu dla 18 dzielnic |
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

## Uruchomienie podsumowania

```bash
./gradlew bootRun
```

Aplikacja czyta z katalogu `data/`:

- `data/processed/*.json`: dane po preprocessingu (kluby, żłobki, przedszkola, parki, mieszkańcy),
- `data/uug.json`: wyniki geokodowania adresów (UUG); placówki w `processed` mają tylko adres, a współrzędne dołączamy z tego pliku,
- `data/msip/dzielnice.json`: granice dzielnic. Przy pierwszym uruchomieniu są pobierane z MSIP i zapisywane, a kolejne uruchomienia nie łączą się z siecią.

Podsumowanie mieszkańców bierze najnowszy stan z pliku. Wypisywanie przy starcie wyłącza `--family-districts.summary.enabled=false`.
