# Dokumentacja projektu – Biuro Podróży (m2)

**Zespół:** Pandy

**Skład:** Alicja Janik, Jakub Stojak, Bartosz Walczak, Jan Furtak

## 1. Opis pracy przy pierwszym kamieniu milowym (kolejność commitów)
1. Dodanie enumów związanych z dostępnością, rodzajem i dostawcami usług oraz reguł określających dostępne rodzaje usług (`chore: add services matrix enums and option rules`).
2. Rozbudowa modelu danych o nowe dane usług oraz portfel pasażera (`chore: update model for service matrix and passenger wallet`).
3. Dodanie zapytań do repozytoriów obsługujących nowe funkcjonalności (`chore: add repository queries`).
4. Implementacja klasy `ContractServiceManager` odpowiedzialnej za zarządzanie usługami przypisanymi do umów (`feature: add ContractServiceManager`).
5. Aktualizacja klasy `DataInitializer` o nowe funkcjonalności (`chore: update DataInitializer`).
6. Dodanie testów jednostkowych sprawdzających reguły macierzy usług (`test: add tests for service matrix rules`).
7. Implementacja operacji CRUD dla danych z m1 (`feature: complete CRUD operations for m1 data`).
8. Dodanie możliwości zamawiania usług dodatkowych w ramach umów (`feature: ordering extra services for contracts`).
9. Wprowadzenie ról użytkowników oraz mechanizmu kontroli uprawnień dostępu (`feature: user roles and access rights`).
10. Dodanie modułów księgowości oraz list zamówień dla dostawców (`feature: accounting and provider order lists`).
11. Refaktoryzacja kodu poprzez usunięcie zbędnego mapowania DTO oraz niepotrzebnego kopiowania rekordów, dodanie pozostałych DTO (`refactor: remove redundant DTO mapping and record copies`).
12. Rozbudowa interfejsu frontendowego o funkcjonalności zarządzania oraz współdzielone obiekty DTO (`feature: extend frontend with management features and shared DTOs`).
13. Rozróżnienie widoków zarządzania umowami, księgowości oraz dostawców w aplikacji frontendowej (`feature: add contract management, accounting and provider views`).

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

## 3. Schemat powiązań i dziedziczenia klas
![Schemat klas](schemat_m2.png)

## 4. Opis stworzonych klas i ich odpowiedzialności
 ### Nowe klasy w pakiecie `model`
* **`PaymentRecord`** - przechowuje informacje o wszystkich wpłatach.
* **`ServiceAvailability`** - enum wyliczający możliwe statusy dostępności usługi: w cenie, opłacona, opcjonalna, niedostępna.
* **`ServiceOption`** - wyznacza zasady dostępności do danych przez usługodawców i możliwe statusy dla danego typu usługi.
* **`ServiceProvider`** - enum wyliczający możliwe typy usługodawców.
* **`ContractServiceItem`** - klasa zbierająca informacje o ilości i statusie usług z `TravelService` dla każdej umowy.

 ### Nowe klasy w pakiecie `repository`
* **`PaymentRecordRepository`** - nowy interfejs rozszerzający `JpaRepository`, oprócz operacji CRUD obsługuje też wyszukiwanie paymentRecord po Id PaymentDue.

 ### Nowe klasy w pakiecie `service`
* **`DtoMapper`** - konwertuje encje domenowe i pozycje usług na obiekty DTO wykorzystywane w warstwie aplikacyjnej/API.
* **`ManagementService`** - zarządza operacjami CRUD oraz walidacją dla biur podróży, osób, klientów, usług, wypoczynków i pozycji cennika.
* **`ProviderOrderService`** - zestawia zamówienia usług (zarówno wliczonych w pakiet, jak i dodatkowych) przypisanych do poszczególnych dostawców.
* **`AccountingService`** - obsługuje rozliczenia, rejestrowanie wpłat, historię płatności oraz podsumowania należności i zaległości dla umów.
* **`ContractManagementService`** - tworzy i aktualizuje umowy oraz zwraca ich podsumowania wraz z ich uczestnikami i podstawowymi należnościami.
* **`ContractOrderService`** - udostępnia opcje i cennik usług dla umowy oraz obsługuje zamawianie i anulowanie usług w ramach kontraktu.
* **`ContractServiceManager`** - wylicza ceny, limity dzienne, pokrycie z portfela pasażera oraz przelicza należności przy zmianach usług na umowie.

 ### Pakiet `security`
* **`AccessPolicy`** - określa reguły dostępu do endpointów API na podstawie roli użytkownika, metody HTTP oraz ścieżki żądania, a w razie potrzeby zwraca komunikaty odmowy.
* **`CurrentUser`** - reprezentuje bieżącego użytkownika (rolę oraz konkretnego dostawcę usług w przypadku roli 'provider') i udostępnia metody pomocnicze do parsowania nagłówków, odczytu z żądania oraz sprawdzania uprawnień edycji.
* **`RoleInterceptor`** - przechwytuje żądania HTTP przed kontrolerem, buduje na podstawie nagłówków obiekt bieżącego użytkownika i odrzuca żądania niespełniające polityki dostępu (zwracając status 400 lub 403 w formacie JSON).
* **`UserRole`** - definiuje enum ról użytkowników w systemie (OFFICE, ACCOUNTING, PROVIDER) wraz z ich polskimi nazwami wyświetlanymi.
* **`WebConfig`** - konfiguruje Spring MVC i rejestruje `RoleInterceptor` dla ścieżek pasujących do wzorca `/api/**`.

 ### Pakiet `dto`
* Zawiera potrzebne schematy DTO, Request dla klas z pakietu `model`, dla niektórych klas istnieją też inne konieczne schematy. Np. dla klasy Contract: `ContractDetailsDto`, `ContractOutputDto`, `ContractSummaryDto`, `ContractRequest`, `ContractUpdateRequest`.
* **`ErrorResponse`** - rekord przechowujący treść wiadomości błędu.

 ### Nowe klasy w pakiecie `controller`
* **`ApiExceptionHandler`** - przechwytuje wyjątki z wybranych kontrolerów REST i mapuje je na odpowiedzi HTTP z odpowiednim statusem (404, 400, 409) oraz obiektem `ErrorResponse`.
* **`ContractController`** - udostępnia endpointy REST do zarządzania umowami (podsumowania, tworzenie, edycja) oraz do przeglądania, zamawiania i anulowania usług w ramach umowy.
* **`ManagementController`** - udostępnia endpointy REST do zarządzania zasobami i katalogiem systemu (biurami, osobami, klientami, usługami, wypoczynkami oraz cennikiem).
* **`ProviderController`** - udostępnia endpointy REST umożliwiające pobranie listy dostawców usług oraz listy zamówień przypisanych do konkretnego dostawcy.
* **`ServiceOptionController`** - udostępnia endpoint REST zwracający dostępne opcje usług wraz z regułami dla podanego typu wypoczynku.
* **`SessionController`** - udostępnia endpointy REST zwracające informacje o bieżącym użytkowniku na podstawie żądania oraz listę dostępnych ról i dostawców do przełączania sesji.
* **`AccountingController`** - udostępnia endpointy REST do przeglądania należności, podsumowań księgowych i historii wpłat oraz do rejestrowania nowych płatności dla umów.

 ### Pakiet `frontend`
* **`MainApp`** - uruchamia aplikację JavaFX, udostępnia przełącznik użytkowników i przełącza zakładki interfejsu w zależności od roli aktualnego użytkownika.
* **`ApiClient`** - komunikuje się z REST API backendu przez RestClient, dołączając nagłówki wybranej roli i dostawcy oraz obsługując operacje na zasobach.
 
### Pakiet `frontend.view`
* **`PaymentView`** - wyświetla zestawienie i podsumowanie płatności za umowy oraz umożliwia rejestrowanie nowych wpłat i przeglądanie ich historii.
* **`PersonView`** - prezentuje tabelę osób zapisanych w systemie i obsługuje ich dodawanie, edycję, odświeżanie oraz usuwanie (gdy użytkownik ma uprawnienia edycji).
* **`PriceView`** - wyświetla pozycje cennika usług i pakietów oraz obsługuje dodawanie, edycję i usuwanie cen.
* **`ProviderView`** - prezentuje listę zamówionych usług dla wybranego dostawcy lub bezpośrednio dla zalogowanego dostawcy.
* **`ServiceOptionView`** - wyświetla tabelę opcji usług i ich reguł dla wybranego typu wypoczynku.
* **`ServiceView`** - prezentuje listę usług oferowanych przez biuro podróży oraz obsługuje ich dodawanie, edycję i usuwanie.
* **`VacationView`** - prezentuje listę wypoczynków wraz z informacją o limicie portfela i powiązanej umowie oraz obsługuje ich dodawanie, edycję i usuwanie.
* **`AgencyView`** - prezentuje listę biur podróży i obsługuje ich dodawanie, edycję, odświeżanie oraz usuwanie.
* **`ClientView`** - prezentuje tabelę klientów biura podróży i obsługuje ich dodawanie, edycję, odświeżanie oraz usuwanie.
* **`ContractView`** - prezentuje przegląd zawartych umów, obsługuje ich dodawanie, edycję, usuwanie, otwieranie szczegółów oraz eksport i import danych CSV.
* **`DialogFactory`** - tworzy i wyświetla okna dialogowe formularzy oraz kontrolki wyboru dla encji i operacji w interfejsie JavaFX.
* **`ViewSupport`** - dostarcza współdzielone komponenty UI, style, formatowanie wartości oraz obsługę asynchronicznego wykonywania zadań w tle z aktualizacją paska statusu i okien dialogowych.
* **`ContractDetailsView`** - wyświetla okno dialogowe ze szczegółami wybranej umowy, uczestnikami, rozliczeniem portfela i zamówionymi usługami oraz umożliwia zamawianie i anulowanie usług.

## 5. Jak zrealizowano wymagane funkcjonalności (klasy i metody)
* **Księgowość:**
  * zrealizowane przez klasy w pakiecie `model`: `PaymentDue`, `PaymentRecord` i w pakiecie `service`: `AccountingService`.
  * wystawione przez endpointy w `AccountingController`.
  * odbierane i edytowalne przez `PaymentView` w widoku.
* **Dostawcy usług:**
  * zrealizowane przez klasy w pakiecie `model`: `ServiceProvider`.
  * wystawione przez endpointy w `ProviderController`.
  * odbierane i edytowalne przez `ProviderView` w widoku.
* **Zamawianie dodatkowych usług:**
  * zrealizowane przez klasy w pakiecie `model`: `ServiceOption`, `ServiceAvailability` i `TravelService`.
  * wystawione przez endpointy w `ServiceOptionController` i `ContractController`.
  * odbierane przez `ServiceOptionView` i `ServiceView` w widoku.
* **Różne prawa odczytu dla biura, księgowości i wykonawców:**
  * zrealizowane przez klasy w pakiecie `security`.
  * informacja o zalogowanym użytkowniku wysyłana w JSON przez widok.
  * przez api udostępniane są tylko dane, do których użytkownik ma dostęp.
* **Testy klas:**
  * pakiety `controller`, `model`, `security`, `service` zawierają testy dla swoich klas.
  * `controller`:
    * **`ContractControllerTest`** - testuje zamawianie usługi na umowie oraz mapowanie konfliktu przy próbie usunięcia ostatniej usługi w pakowaniu dynamicznym z wykorzystaniem `ApiExceptionHandler`.
    * **`ManagementControllerTest`** - testuje tworzenie wypoczynku oraz obsługę błędów 409 Conflict i 404 Not Found zwracanych przez `ApiExceptionHandler` dla `ManagementController`.
  * `model`:
    * **`ModelUpdatesTest`** - testuje przeliczanie kwoty należności po zmianie kwoty bazowej, uzupełnianie brakującego dostawcy usługi oraz sprawdzanie zewnętrzności dostawców.
    * **`PaymentDueTest`** - testuje zmianę statusu płatności przy wpłatach, odrzucanie niepoprawnych kwot, wpływ nowej usługi na status po pełnej wpłacie oraz warunki przeterminowania należności.
    * **`ServiceMatrixAndRulesTest`** - testuje macierz reguł i dostawców dla typów wypoczynku, limity dzienne na uczestnika, działanie portfela pasażera oraz wymagania i usuwanie usług w pakowaniu dynamicznym.
  * `security`:
    * **`AccessPolicyTest`** - testuje reguły autoryzacji w `AccessPolicy` dla ról biura, księgowości, dostawcy oraz endpointów sesji.
    * **`CurrentUserTest`** - testuje tworzenie i walidację obiektu `CurrentUser` na podstawie nagłówków roli i dostawcy.
    * **`RoleInterceptorTest`** - testuje przechwytywanie żądań przez `RoleInterceptor` z `AccessPolicy` (domyślną rolę, blokowanie niedozwolonych akcji, błędy nagłówków oraz listę użytkowników sesji).
  * `service`:
    * **`ManagementServiceTest`** - testuje logikę zarządzania wypoczynkami, cennikiem, klientami, osobami i agencjami w `ManagementService` (m.in. walidację dat i usuwania, limit portfela, reguły z macierzy usług oraz unikalność danych).
    * **`ProviderOrderServiceTest`** - testuje zestawianie zamówień dla dostawców zewnętrznych i wewnętrznych w `ProviderOrderService` w zależności od typu wypoczynku, pakietu oraz zamówionych usług.
    * **`AccountingServiceTest`** - testuje rejestrowanie płatności, obsługę historii wpłat, walidację błędnych kwot, brakujące należności oraz wyliczanie podsumowań i zaległości w `AccountingService`.
    * **`ContractManagementServiceTest`** - testuje tworzenie, walidację i aktualizację umów w `ContractManagementService`, w tym uczestników, należności, wymóg usług dla pakowania dynamicznego oraz przeliczanie kwot.
    * **`ContractOrderServiceTest`** - testuje pobieranie opcji i dostępnych usług, szczegóły umowy z rozliczeniem portfela oraz zamawianie usług z walidacją dat w `ContractOrderService`.