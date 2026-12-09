# Dokumentacja projektu – Biuro Podróży (m1)

**Zespół:** Pandy

**Skład:** Alicja Janik, Jakub Stojak, Bartosz Walczak, Jan Furtak

## 1. Opis pracy przy pierwszym kamieniu milowym (kolejność commitów)

**Branch `milestone-1`**: branch utworzony w celu realizacji pierwszego kamienia milowego.

1. Konfiguracja bazy danych H2 (`chore: add h2 database`).
2. Utworzenie pierwszych modeli i repozytoriów dla osób, klientów, biura podróży, umów i wypoczynku (`chore: add Person, Client, TravelAgency, Contract, and Vacation models and repositories`).
3. Dodanie pozostałych klas modelu związanych z usługami, cennikiem i płatnościami (`chore: add ContractServiceItem, PaymentDue, PriceListItem and TravelService`).
4. Utworzenie repozytoriów dla nowo dodanych klas (`chore: add Repositories for new classes`).
5. Implementacja kontrolera REST API oraz klasy inicjalizującej przykładowe dane (`chore: add ApiController and DataInitializer`).
6. Uzupełnienie modelu `Vacation` o pole lokalizacji (`chore: add location field to vacation`).
7. Drobne poprawki w konfiguracji projektu (`fix: minor configuration fixes`).
8. Dodanie serwisu do eksportu i importu bazy danych do plików CSV (`feature: add csv service`).
9. Stworzenie interfejsu graficznego aplikacji w JavaFX (`feature: add JavaFX frontend`).
10. Podpięcie obsługi CSV (przyciski eksportu i importu) do widoku JavaFX (`feature: add csv service to frontend`).
11. Napisanie testów jednostkowych dla `ApiController` oraz `CsvService` (`chore: add tests for ApiController and CsvService`).

## 2. Wykorzystane technologie, narzędzia i mechanizmy OOP / bazodanowe

### Technologie i narzędzia

* **Java 25** – główny język projektu.

* **Spring Boot 4.2.0 (Spring Web, Spring Data JPA z Hibernate, `JdbcTemplate`)** – szkielet aplikacji, obsługa żądań HTTP i komunikacja z bazą danych; `JdbcTemplate` jest używany w `CsvService`, a `RestClient` w kliencie JavaFX.

* **Baza danych H2** – relacyjna baza danych zapisywana do pliku (`travel-agency.mv.db`), z dostępem przez konsolę H2.

* **Gradle** – narzędzie do budowania projektu i zarządzania zależnościami.

* **JavaFX 25** – prosty interfejs okienkowy do wyświetlania tabeli umów i wywoływania eksportu/importu CSV.

* **JUnit 5, Mockito i Spring Test (MockMvc, `@JdbcTest`)** – testy jednostkowe kontrolera oraz serwisu CSV (oraz test ładowania kontekstu Springa).

### Zastosowane mechanizmy programowania obiektowego i bazodanowego

* **Dziedziczenie i polimorfizm:** abstrakcyjna klasa `Vacation`, po której dziedziczą trzy konkretne rodzaje wypoczynku (`AllInclusiveVacation`, `CruiseShipVacation`, `DynamicPackagingVacation`). Każda podklasa nadpisuje metodę `getVacationType()`. W bazie danych zastosowaliśmy strategię `InheritanceType.JOINED` z kolumną rozróżniającą `vacation_type`.

* **Enkapsulacja:** pola w klasach modelu są ukryte (`private` / `protected`), dostęp odbywa się przez gettery i settery, a wymagane pola są sprawdzane w konstruktorach przez `Objects.requireNonNull` (np. w `TravelAgency`, `Person`, `Client`, `Contract`, `Vacation`).

* **Wzorzec Repository:** interfejsy dziedziczące po `JpaRepository` zapewniają gotowe operacje CRUD bez pisania zapytań SQL ręcznie.

* **DTO (Data Transfer Object):** rekordy służące do przesyłania tylko potrzebnych danych między backendem a frontendem – po stronie backendu rekordy zagnieżdżone w `ApiController` (m.in. `ContractOutputDto`, `AgencyDto`, `PersonDto`, `ClientDto`, `PriceDto`, `PaymentDto`), po stronie frontendu rekord `ContractDto`.

* **Relacje bazodanowe w JPA:**

  * `1:1` (`@OneToOne`) – np. `Contract` z `Vacation` oraz `Contract` z `PaymentDue`, a także `Client` z `Person` (gdzie `Client` współdzieli klucz główny z `Person` przez `@MapsId`).

  * `1:N` / `N:1` (`@ManyToOne`, `@OneToMany`) – np. jedno biuro podróży (`TravelAgency`) ma wiele umów (`Contract`) i pozycji w cenniku (`PriceListItem`); jeden klient (`Client`) może mieć wiele umów; jedna umowa ma wiele pozycji usług (`ContractServiceItem`); jedna usługa (`TravelService`) może występować w wielu pozycjach cennika i pozycjach umów. Relacja `TravelAgency` → `PriceListItem` jest mapowana jednostronnie (tylko od strony `PriceListItem`), natomiast `TravelAgency` → `Contract` oraz `Client` → `Contract` dwustronnie.

  * `M:N` (`@ManyToMany`) – przypisanie wielu uczestników (`Person`) do jednej umowy (`Contract`) przez tabelę pośrednią `contract_participants`.

## 3. Schemat powiązań i dziedziczenia klas

![Schemat klas](schemat_m1.png)

## 4. Opis stworzonych klas i ich odpowiedzialności

### Pakiet `model` (encje bazodanowe)

* **`TravelAgency`** – przechowuje dane biura podróży (NIP, nazwa, e-mail, telefon, adres) i zbiór jego umów.

* **`Person`** – reprezentuje osobę (PESEL, imię, nazwisko, data urodzenia) – może być klientem i/lub uczestnikiem wycieczki (ta sama osoba może pełnić obie role).

* **`Client`** – reprezentuje klienta podpisującego umowę (e-mail, telefon, adres) i zbiór jego umów; powiązana 1:1 z klasą `Person` (współdzielony klucz główny).

* **`Vacation` (abstrakcyjna)** – wspólna baza dla ofert wypoczynku (nazwa oferty, lokalizacja, data rozpoczęcia i zakończenia).

  * **`AllInclusiveVacation`** – wypoczynek w opcji All Inclusive.

  * **`CruiseShipVacation`** – rejs statkiem wycieczkowym.

  * **`DynamicPackagingVacation`** – wypoczynek w opcji dynamicznego pakietowania.

* **`VacationType` (enum)** – typ wyliczeniowy określający trzy formy wypoczynku.

* **`Contract`** – główna klasa umowy (numer umowy, data podpisania, status); spina ze sobą klienta, biuro podróży, wybrany wypoczynek, zbiór uczestników oraz należności.

* **`TravelService`** – podstawowa usługa oferowana przez biuro (nazwa, opis, kategoria, typ wypoczynku).

* **`PriceListItem`** – wpis w cenniku dla konkretnego biura i usługi (typ wypoczynku, cena jednostkowa, czy usługa jest wliczona w cenę pakietu, daty obowiązywania).

* **`ContractServiceItem`** – konkretna usługa dodana do umowy wraz z liczbą sztuk, zapamiętaną ceną (`recordedPrice`) i informacją, czy jest dodatkowo płatna.

* **`PaymentDue`** – należności za umowę (kwota bazowa, kwota za usługi dodatkowe, suma `totalAmount`, wpłacona kwota, termin i status płatności).

### Pakiet `repository`

* **`TravelAgencyRepository`, `PersonRepository`, `ClientRepository`, `VacationRepository`, `ContractRepository`, `TravelServiceRepository`, `PriceListItemRepository`, `ContractServiceItemRepository`, `PaymentDueRepository`** – interfejsy rozszerzające `JpaRepository`, obsługujące zapis, odczyt i usuwanie danych z bazy.

### Pakiet `service` i `config`

* **`CsvService`** – klasa obsługująca eksport wszystkich tabel z bazy H2 do plików `.csv` oraz import z tych plików (domyślny katalog: `csv_data`).

* **`DataInitializer`** – klasa konfiguracyjna (`@Configuration`, metoda `@PostConstruct`) uruchamiana przy starcie aplikacji, która wrzuca przykładowe dane do bazy, jeśli nie ma w niej jeszcze żadnej umowy (biuro, osoby, klienta, wypoczynek, usługę, cennik, umowę, pozycję usługi i należność).

### Pakiet `controller`

* **`ApiController`** – kontroler REST udostępniający endpointy `/api/...` do zarządzania danymi (odczyt, a dla części zasobów także dodawanie i usuwanie), pobierania listy umów oraz uruchamiania eksportu/importu CSV.

### Pakiet `frontend`

* **`MainApp`** – okno aplikacji JavaFX z tabelą zawartych umów i przyciskami do odświeżania oraz obsługi CSV.

* **`ApiClient`** – klasa łącząca się z backendem (`http://localhost:8080/api`) przez `RestClient`; pobiera listę umów (`getContracts()`) i wywołuje eksport/import CSV (`exportCsv()`, `importCsv()`).

* **`ContractDto`** – prosty rekord (numer umowy, typ wypoczynku, klient, uczestnicy, kwota) przechowujący dane pojedynczej umowy do wyświetlenia w tabeli.

## 5. Jak zrealizowano wymagane funkcjonalności (klasy i metody)

* **Model obiektowy, relacje i operacje CRUD na bazach:**

  * zrealizowane przez klasy w pakiecie `model` oraz interfejsy w pakiecie `repository` (`findAll()`, `save()`, `deleteById()`),

  * wystawione przez metody w `ApiController`: `getAgencies()`, `addAgency()`, `delAgency()`, `getPersons()`, `addPerson()`, `delPerson()`, `getClients()`, `delClient()`, `getServices()`, `addService()`, `delService()`, `getPrices()`, `getPayments()`, `getContractsOutput()`, `delContract()`; dla klientów, cen, płatności i umów wystawiono tylko część operacji CRUD (odpowiednio: odczyt i usuwanie, odczyt, odczyt, odczyt i usuwanie).

* **Output (lista umów z typem wypoczynku, numerem, klientem, uczestnikami i kwotą):**

  * po stronie backendu: metoda `ApiController.getContractsOutput()` (`GET /api/contracts`), która pobiera umowy z `ContractRepository` i mapuje je na `ContractOutputDto`,

  * po stronie widoku: metoda `MainApp.createTable()` tworzy kolumny tabeli, a `MainApp.loadContracts()` pobiera dane przez `ApiClient.getContracts()` i wyświetla je na ekranie.

* **Zaciąganie i zrzucanie danych ze wszystkich baz do pliku `.csv`:**

  * metoda `CsvService.exportAll(String dir)` pobiera nazwy wszystkich tabel z `INFORMATION_SCHEMA.TABLES` i zapisuje każdą z nich do osobnego pliku `.csv` poleceniem H2 `CALL CSVWRITE(...)`,

  * metoda `CsvService.importAll(String dir)` wyłącza tymczasowo sprawdzanie kluczy obcych (`SET REFERENTIAL_INTEGRITY FALSE`), a następnie dla każdej tabeli, dla której istnieje plik `.csv`, czyści ją (`DELETE FROM`) i wczytuje dane poleceniem `CSVREAD(...)` (tabele bez pliku pozostają bez zmian),

  * wywoływane przez `ApiController.exportCsv()` (`POST /api/csv/export`) oraz `ApiController.importCsv()` (`POST /api/csv/import`).

* **Testy klas:**

  * `ApiControllerTest` – testuje endpointy REST na zamockowanych repozytoriach (pobieranie umów, w tym umowy bez należności, pobieranie klientów i płatności, eksport/import CSV),

  * `CsvServiceTest` – sprawdza zapis tabel z bazy H2 do plików `.csv` (także pustej tabeli) oraz ich ponowne wczytanie, w tym zastępowanie istniejących danych i pozostawienie tabeli bez zmian, gdy brakuje pliku,

  * `TravelAgencyApplicationTests` – sprawdza, czy kontekst aplikacji Spring poprawnie się uruchamia.
