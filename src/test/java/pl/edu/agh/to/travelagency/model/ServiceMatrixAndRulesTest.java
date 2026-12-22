package pl.edu.agh.to.travelagency.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;
import pl.edu.agh.to.travelagency.model.vacation.CruiseShipVacation;
import pl.edu.agh.to.travelagency.model.vacation.DynamicPackagingVacation;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.*;
import pl.edu.agh.to.travelagency.service.ContractServiceManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceMatrixAndRulesTest {

    @Mock
    private ContractRepository contractRepo;
    @Mock
    private TravelServiceRepository serviceRepo;
    @Mock
    private PriceListItemRepository priceRepo;
    @Mock
    private ContractServiceItemRepository contractServiceRepo;
    @Mock
    private PaymentDueRepository paymentRepo;

    private ContractServiceManager manager;
    private TravelAgency agency;
    private Client client;

    @BeforeEach
    void setUp() {
        manager = new ContractServiceManager(contractRepo, serviceRepo, priceRepo, contractServiceRepo, paymentRepo);
        agency = new TravelAgency("1234567890", "SunTravel", "a@b.pl", "123456789", "Krakow");
        Person person = new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1));
        client = new Client(person, "jan@example.com", "500600700", "Krakow");
    }

    @Test
    void serviceMatrixMatchesSpecificationForAllVacationTypes() {
        assertEquals(13, ServiceOption.values().length);

        // Samolot
        assertEquals(new ServiceOption.ServiceRule(ServiceAvailability.INCLUDED, 0), ServiceOption.FLIGHT.ruleFor(VacationType.ALL_INCLUSIVE));
        assertEquals(new ServiceOption.ServiceRule(ServiceAvailability.OPTIONAL, 0), ServiceOption.FLIGHT.ruleFor(VacationType.CRUISE_SHIP));
        assertEquals(new ServiceOption.ServiceRule(ServiceAvailability.OPTIONAL, 0), ServiceOption.FLIGHT.ruleFor(VacationType.DYNAMIC_PACKAGING));
        assertEquals(ServiceProvider.AIRLINE, ServiceOption.FLIGHT.providerFor(VacationType.ALL_INCLUSIVE));

        // Pokój w hotelu lub kabina
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.ACCOMMODATION.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.ACCOMMODATION.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.OPTIONAL, ServiceOption.ACCOMMODATION.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());
        assertEquals(ServiceProvider.HOTEL, ServiceOption.ACCOMMODATION.providerFor(VacationType.ALL_INCLUSIVE));
        assertEquals(ServiceProvider.SHIP, ServiceOption.ACCOMMODATION.providerFor(VacationType.CRUISE_SHIP));

        // Posiłki
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.MEALS.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.MEALS.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.OPTIONAL, ServiceOption.MEALS.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        // Przekąski i Drinki
        assertEquals(new ServiceOption.ServiceRule(ServiceAvailability.INCLUDED, 2), ServiceOption.SNACKS.ruleFor(VacationType.CRUISE_SHIP));
        assertEquals(new ServiceOption.ServiceRule(ServiceAvailability.INCLUDED, 3), ServiceOption.DRINKS.ruleFor(VacationType.CRUISE_SHIP));
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.SNACKS.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.DRINKS.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        // Fitness i Masaż
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.FITNESS.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.PAID, ServiceOption.FITNESS.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.FITNESS.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());
        assertEquals(ServiceAvailability.PAID, ServiceOption.MASSAGE.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.PAID, ServiceOption.MASSAGE.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.MASSAGE.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        // Basen/plaża, Wycieczki, Sklep, Ubezpieczenie, Portfel, Samochód
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.POOL_BEACH.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.POOL_BEACH.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.POOL_BEACH.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        assertEquals(ServiceAvailability.PAID, ServiceOption.EXCURSIONS.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.PAID, ServiceOption.EXCURSIONS.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.OPTIONAL, ServiceOption.EXCURSIONS.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        assertEquals(ServiceAvailability.PAID, ServiceOption.SHOP.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.PAID, ServiceOption.SHOP.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.SHOP.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.BASIC_INSURANCE.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.BASIC_INSURANCE.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.OPTIONAL, ServiceOption.BASIC_INSURANCE.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.PASSENGER_WALLET.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.INCLUDED, ServiceOption.PASSENGER_WALLET.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.PASSENGER_WALLET.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());

        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.CAR_RENTAL.ruleFor(VacationType.ALL_INCLUSIVE).availability());
        assertEquals(ServiceAvailability.NOT_APPLICABLE, ServiceOption.CAR_RENTAL.ruleFor(VacationType.CRUISE_SHIP).availability());
        assertEquals(ServiceAvailability.OPTIONAL, ServiceOption.CAR_RENTAL.ruleFor(VacationType.DYNAMIC_PACKAGING).availability());
    }

    @Test
    void externalProviderFlagCoversAllDynamicPackagingServices() {
        assertTrue(ServiceOption.FLIGHT.isExternalFor(VacationType.ALL_INCLUSIVE));
        assertTrue(ServiceOption.BASIC_INSURANCE.isExternalFor(VacationType.CRUISE_SHIP));
        assertTrue(ServiceOption.EXCURSIONS.isExternalFor(VacationType.ALL_INCLUSIVE));
        assertTrue(ServiceOption.CAR_RENTAL.isExternalFor(VacationType.DYNAMIC_PACKAGING));

        assertFalse(ServiceOption.ACCOMMODATION.isExternalFor(VacationType.ALL_INCLUSIVE));
        assertFalse(ServiceOption.MEALS.isExternalFor(VacationType.CRUISE_SHIP));
        assertTrue(ServiceOption.ACCOMMODATION.isExternalFor(VacationType.DYNAMIC_PACKAGING));
        assertTrue(ServiceOption.MEALS.isExternalFor(VacationType.DYNAMIC_PACKAGING));
    }

    @Test
    void rejectsNotApplicableService() {
        TravelService car = serviceFor(ServiceOption.CAR_RENTAL, VacationType.ALL_INCLUSIVE);
        PriceListItem price = priceItem(car, VacationType.ALL_INCLUSIVE, new BigDecimal("350.00"), ServiceAvailability.NOT_APPLICABLE, 0);

        assertThrows(IllegalArgumentException.class, () -> manager.calculatePricing(price, 1, 0));
    }

    @Test
    void rejectsPriceListItemInconsistentWithMatrix() {
        TravelService trip = serviceFor(ServiceOption.EXCURSIONS, VacationType.ALL_INCLUSIVE);
        PriceListItem invalid = priceItem(trip, VacationType.ALL_INCLUSIVE, new BigDecimal("300.00"), ServiceAvailability.INCLUDED, 0);

        assertThrows(IllegalStateException.class, () -> manager.calculatePricing(invalid, 1, 0));
    }

    @Test
    void enforcesCruiseShipDailyLimitsPerParticipantForSnacksAndDrinks() {
        TravelService snacks = serviceFor(ServiceOption.SNACKS, VacationType.CRUISE_SHIP);
        PriceListItem snackPrice = priceItem(snacks, VacationType.CRUISE_SHIP, new BigDecimal("20.00"), ServiceAvailability.INCLUDED, 2);

        // 1 uczestnik: 2 w limicie dziennym -> bez opłaty
        ContractServiceManager.ItemPricing withinLimit = manager.calculatePricing(snackPrice, 2, 0, 1);
        assertEquals(0, withinLimit.chargeableQuantity());
        assertEquals(0, withinLimit.recordedPrice().compareTo(BigDecimal.ZERO));
        assertFalse(withinLimit.extraPaid());

        // 2 uczestników: 4 przekąski dziennie w cenie
        ContractServiceManager.ItemPricing twoParticipantsFree = manager.calculatePricing(snackPrice, 4, 0, 2);
        assertEquals(0, twoParticipantsFree.chargeableQuantity());
        assertFalse(twoParticipantsFree.extraPaid());

        // 2 uczestników: 4 już zamówione tego dnia, kolejne 2 sztuki -> obie płatne
        ContractServiceManager.ItemPricing overLimit = manager.calculatePricing(snackPrice, 2, 4, 2);
        assertEquals(2, overLimit.chargeableQuantity());
        assertEquals(0, overLimit.recordedPrice().compareTo(new BigDecimal("40.00")));
        assertTrue(overLimit.extraPaid());

        // 2 uczestników, limit 3 drinki/os. (= 6/dzień): zamówienie 7 drinków -> 1 płatny
        TravelService drinks = serviceFor(ServiceOption.DRINKS, VacationType.CRUISE_SHIP);
        PriceListItem drinkPrice = priceItem(drinks, VacationType.CRUISE_SHIP, new BigDecimal("30.00"), ServiceAvailability.INCLUDED, 3);
        ContractServiceManager.ItemPricing mixed = manager.calculatePricing(drinkPrice, 7, 0, 2);
        assertEquals(1, mixed.chargeableQuantity());
        assertEquals(0, mixed.recordedPrice().compareTo(new BigDecimal("30.00")));
        assertTrue(mixed.extraPaid());

        // Niepoprawna liczba uczestników
        assertThrows(IllegalArgumentException.class, () -> manager.calculatePricing(snackPrice, 1, 0, 0));
    }

    @Test
    void addServiceToContractUsesContractParticipantCountForDailyLimit() {
        UUID contractId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();
        UUID agencyId = UUID.randomUUID();
        LocalDate day1 = LocalDate.of(2026, 8, 2);

        TravelAgency mockedAgency = spy(agency);
        when(mockedAgency.getId()).thenReturn(agencyId);

        Person secondPerson = new Person("92020254321", "Anna", "Kowalska", LocalDate.of(1992, 2, 2));
        CruiseShipVacation cruise = new CruiseShipVacation("Morze Śródziemne", "Włochy",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 8));
        Contract contract = new Contract(client, mockedAgency, "UM/2026/CRUISE-LIMIT", cruise, LocalDate.now());
        contract.getParticipants().add(client.getPerson());
        contract.getParticipants().add(secondPerson);

        TravelService snacks = spy(serviceFor(ServiceOption.SNACKS, VacationType.CRUISE_SHIP));
        when(snacks.getId()).thenReturn(serviceId);
        PriceListItem snackPrice = new PriceListItem(mockedAgency, snacks, VacationType.CRUISE_SHIP,
                new BigDecimal("20.00"), true,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                ServiceAvailability.INCLUDED, 2);

        // 3 przekąski już zamówione tego dnia przy 2 uczestnikach (limit = 4)
        ContractServiceItem existing = new ContractServiceItem(contract, snacks, 3, false, BigDecimal.ZERO, day1);
        PaymentDue payment = new PaymentDue(contract, new BigDecimal("4000.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, LocalDate.of(2026, 7, 15), "UNPAID");

        when(contractRepo.findById(contractId)).thenReturn(Optional.of(contract));
        when(serviceRepo.findById(serviceId)).thenReturn(Optional.of(snacks));
        when(priceRepo.findByTravelAgencyIdAndServiceIdAndVacationType(agencyId, serviceId, VacationType.CRUISE_SHIP))
                .thenReturn(List.of(snackPrice));
        when(contractServiceRepo.findByContractId(contractId)).thenReturn(List.of(existing));
        when(paymentRepo.findByContractId(contractId)).thenReturn(Optional.of(payment));
        when(contractServiceRepo.save(any(ContractServiceItem.class))).thenAnswer(inv -> inv.getArgument(0));

        // Zamówienie kolejnych 3 sztuk -> 1 darmowa (do 4), 2 płatne po 20 PLN = 40 PLN (pokryte z portfela)
        ContractServiceItem added = manager.addServiceToContract(contractId, serviceId, 3, day1);
        assertTrue(added.isExtraPaid());
        assertEquals(0, added.getRecordedPrice().compareTo(new BigDecimal("40.00")));
        assertEquals(0, added.getWalletCoveredAmount().compareTo(new BigDecimal("40.00")));
        assertEquals(0, payment.getExtraServicesAmount().compareTo(new BigDecimal("40.00")));
        assertEquals(0, payment.getWalletCoveredAmount().compareTo(new BigDecimal("40.00")));
        assertEquals(0, payment.getTotalAmount().compareTo(new BigDecimal("4000.00")));
    }

    @Test
    void cruiseShipPassengerWalletCoversPaidServicesUpToLimitAndChargesExcess() {
        CruiseShipVacation cruise = new CruiseShipVacation("Morze Śródziemne", "Włochy",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 8));
        assertEquals(0, cruise.getPassengerWalletLimit().compareTo(new BigDecimal("1000.00")));

        Contract contract = new Contract(client, agency, "UM/2026/CRUISE", cruise, LocalDate.now());
        PaymentDue payment = new PaymentDue(contract, new BigDecimal("4000.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, LocalDate.of(2026, 7, 15), "UNPAID");

        TravelService massage = serviceFor(ServiceOption.MASSAGE, VacationType.CRUISE_SHIP);
        TravelService excursion = serviceFor(ServiceOption.EXCURSIONS, VacationType.CRUISE_SHIP);

        ContractServiceItem item1 = new ContractServiceItem(contract, massage, 2, true, new BigDecimal("600.00"), LocalDate.of(2026, 8, 2));
        ContractServiceItem item2 = new ContractServiceItem(contract, excursion, 2, true, new BigDecimal("700.00"), LocalDate.of(2026, 8, 4));

        ContractServiceManager.WalletSummary summary = manager.applyPassengerWalletAndRecalculate(
                contract, List.of(item1, item2), payment);

        assertEquals(0, summary.walletLimit().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, summary.walletUsed().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, summary.walletRemaining().compareTo(BigDecimal.ZERO));
        assertEquals(0, summary.grossExtraAmount().compareTo(new BigDecimal("1300.00")));
        assertEquals(0, summary.outOfPocketExtraAmount().compareTo(new BigDecimal("300.00")));

        assertEquals(0, item1.getWalletCoveredAmount().compareTo(new BigDecimal("600.00")));
        assertEquals(0, item1.getOutOfPocketAmount().compareTo(BigDecimal.ZERO));
        assertEquals(0, item2.getWalletCoveredAmount().compareTo(new BigDecimal("400.00")));
        assertEquals(0, item2.getOutOfPocketAmount().compareTo(new BigDecimal("300.00")));

        assertEquals(0, payment.getExtraServicesAmount().compareTo(new BigDecimal("1300.00")));
        assertEquals(0, payment.getWalletCoveredAmount().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, payment.getTotalAmount().compareTo(new BigDecimal("4300.00")));
    }

    @Test
    void allInclusiveHasNoPassengerWallet() {
        Vacation ai = new AllInclusiveVacation("Grecja", "Rodos", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 8));
        Contract contract = new Contract(client, agency, "UM/2026/AI", ai, LocalDate.now());
        PaymentDue payment = new PaymentDue(contract, new BigDecimal("3500.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, LocalDate.of(2026, 6, 15), "UNPAID");

        TravelService massage = serviceFor(ServiceOption.MASSAGE, VacationType.ALL_INCLUSIVE);
        ContractServiceItem item = new ContractServiceItem(contract, massage, 1, true, new BigDecimal("250.00"), LocalDate.of(2026, 7, 3));

        ContractServiceManager.WalletSummary summary = manager.applyPassengerWalletAndRecalculate(contract, List.of(item), payment);

        assertEquals(0, summary.walletLimit().compareTo(BigDecimal.ZERO));
        assertEquals(0, summary.walletUsed().compareTo(BigDecimal.ZERO));
        assertEquals(0, payment.getTotalAmount().compareTo(new BigDecimal("3750.00")));
    }

    @Test
    void dynamicPackagingRequiresAtLeastOneService() {
        Vacation dynamic = new DynamicPackagingVacation("Rzym", "Włochy",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 5));
        assertTrue(dynamic.requiresAtLeastOneService());

        assertThrows(IllegalStateException.class, () -> manager.validateContractServices(dynamic, List.of()));

        Contract contract = new Contract(client, agency, "UM/2026/DP", dynamic, LocalDate.now());
        TravelService flight = serviceFor(ServiceOption.FLIGHT, VacationType.DYNAMIC_PACKAGING);
        ContractServiceItem flightItem = new ContractServiceItem(contract, flight, 1, true, new BigDecimal("800.00"), LocalDate.of(2026, 9, 1));

        assertDoesNotThrow(() -> manager.validateContractServices(dynamic, List.of(flightItem)));
    }

    @Test
    void preventsRemovingLastServiceFromDynamicPackagingContract() {
        UUID contractId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        Vacation dynamic = new DynamicPackagingVacation("Barcelona", "Hiszpania",
                LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 14));
        Contract contract = new Contract(client, agency, "UM/2026/DP2", dynamic, LocalDate.now());
        TravelService car = serviceFor(ServiceOption.CAR_RENTAL, VacationType.DYNAMIC_PACKAGING);
        ContractServiceItem item = spy(new ContractServiceItem(contract, car, 1, true, new BigDecimal("350.00"), LocalDate.of(2026, 9, 10)));
        when(item.getId()).thenReturn(itemId);

        when(contractRepo.findById(contractId)).thenReturn(Optional.of(contract));
        when(contractServiceRepo.findByContractId(contractId)).thenReturn(List.of(item));

        assertThrows(IllegalStateException.class, () -> manager.removeServiceFromContract(contractId, itemId));
        verify(contractServiceRepo, never()).delete(any());
    }

    private TravelService serviceFor(ServiceOption option, VacationType type) {
        return new TravelService(option.getDisplayName(), option.getDisplayName(), option.getCategory(),
                null, option.providerFor(type), option);
    }

    private PriceListItem priceItem(TravelService service, VacationType type, BigDecimal unitPrice,
                                    ServiceAvailability availability, int dailyLimit) {
        return new PriceListItem(agency, service, type, unitPrice,
                availability == ServiceAvailability.INCLUDED,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                availability, dailyLimit);
    }
}
