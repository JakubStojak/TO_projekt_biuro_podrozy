package pl.edu.agh.to.travelagency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;
import pl.edu.agh.to.travelagency.model.vacation.CruiseShipVacation;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagementServiceTest {

    @Mock private TravelAgencyRepository agencyRepo;
    @Mock private PersonRepository personRepo;
    @Mock private ClientRepository clientRepo;
    @Mock private TravelServiceRepository serviceRepo;
    @Mock private VacationRepository vacationRepo;
    @Mock private PriceListItemRepository priceRepo;
    @Mock private ContractRepository contractRepo;
    @Mock private ContractServiceManager contractServiceManager;

    private ManagementService service;

    @BeforeEach
    void setUp() {
        service = new ManagementService(agencyRepo, personRepo, clientRepo, serviceRepo, vacationRepo,
                priceRepo, contractRepo, contractServiceManager);
    }

    @Test
    void createsCruiseVacationWithDefaultWallet() {
        when(vacationRepo.save(any(Vacation.class))).thenAnswer(inv -> inv.getArgument(0));

        VacationDto dto = service.createVacation(new VacationRequest(VacationType.CRUISE_SHIP, "Rejs", "Genua",
                LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8), null));

        assertEquals(VacationType.CRUISE_SHIP, dto.type());
        assertEquals(0, dto.passengerWalletLimit().compareTo(new BigDecimal("1000.00")));
        assertNull(dto.contractNumber());
    }

    @Test
    void rejectsVacationEndingBeforeStart() {
        assertThrows(IllegalArgumentException.class, () -> service.createVacation(new VacationRequest(
                VacationType.ALL_INCLUSIVE, "Grecja", "Kreta", LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 1), null)));
        verify(vacationRepo, never()).save(any());
    }

    @Test
    void cannotDeleteVacationUsedByContract() {
        UUID id = UUID.randomUUID();
        when(vacationRepo.existsById(id)).thenReturn(true);
        when(contractRepo.existsByVacationId(id)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.deleteVacation(id));
        verify(vacationRepo, never()).deleteById(any());
    }

    @Test
    void walletChangeRecalculatesContractPayment() {
        UUID vacationId = UUID.randomUUID();
        UUID contractId = UUID.randomUUID();
        CruiseShipVacation cruise = new CruiseShipVacation("Rejs", "Genua", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8));
        Contract contract = spy(new Contract(
                new Client(new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1)), "j@o2.pl", "1", "Krakow"),
                new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow"), "UM/7", cruise));
        when(contract.getId()).thenReturn(contractId);
        when(vacationRepo.findById(vacationId)).thenReturn(Optional.of(cruise));
        when(contractRepo.findByVacationId(vacationId)).thenReturn(Optional.of(contract));
        when(vacationRepo.save(any(Vacation.class))).thenAnswer(inv -> inv.getArgument(0));

        VacationDto dto = service.updateVacation(vacationId,
                new VacationRequest(null, null, null, null, null, new BigDecimal("1500.00")));

        assertEquals(0, dto.passengerWalletLimit().compareTo(new BigDecimal("1500.00")));
        assertEquals("UM/7", dto.contractNumber());
        verify(contractServiceManager).recalculateContractPayments(contractId);
    }

    @Test
    void walletCanOnlyBeSetForCruise() {
        UUID id = UUID.randomUUID();
        when(vacationRepo.findById(id)).thenReturn(Optional.of(
                new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10))));
        when(contractRepo.findByVacationId(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.updateVacation(id,
                new VacationRequest(null, null, null, null, null, new BigDecimal("500.00"))));
    }

    @Test
    void priceRulesComeFromServiceMatrix() {
        UUID agencyId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();
        TravelAgency agency = new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow");
        TravelService snacks = new TravelService("Przekąski", "", "Wyżywienie", null,
                ServiceProvider.RESTAURANT, ServiceOption.SNACKS);
        when(agencyRepo.findById(agencyId)).thenReturn(Optional.of(agency));
        when(serviceRepo.findById(serviceId)).thenReturn(Optional.of(snacks));
        when(priceRepo.save(any(PriceListItem.class))).thenAnswer(inv -> inv.getArgument(0));

        PriceDetailsDto dto = service.createPrice(new PriceRequest(agencyId, serviceId, VacationType.CRUISE_SHIP,
                new BigDecimal("20.00"), null, null, ServiceAvailability.PAID, 0));

        assertEquals(ServiceAvailability.INCLUDED, dto.availability());
        assertEquals(2, dto.includedDailyLimit());
        assertTrue(dto.includedInPackage());
        verify(contractServiceManager).validatePriceListItem(any(PriceListItem.class));
    }

    @Test
    void cannotMakeClientTwiceFromSamePerson() {
        UUID personId = UUID.randomUUID();
        Person jan = new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1));
        new Client(jan, "jan@o2.pl", "1", "Krakow");
        when(personRepo.findById(personId)).thenReturn(Optional.of(jan));

        assertThrows(IllegalStateException.class,
                () -> service.createClient(new ClientRequest(personId, "x@y.pl", "2", "Warszawa")));
        verify(clientRepo, never()).save(any());
    }

    @Test
    void updatePersonRejectsDuplicatePesel() {
        UUID id = UUID.randomUUID();
        Person jan = new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1));
        Person other = new Person("92020254321", "Anna", "Kowalska", LocalDate.of(1992, 2, 2));
        when(personRepo.findById(id)).thenReturn(Optional.of(jan));
        when(personRepo.findByPersonalId("92020254321")).thenReturn(Optional.of(other));

        assertThrows(IllegalStateException.class,
                () -> service.updatePerson(id, new PersonRequest("92020254321", null, null, null)));
    }

    @Test
    void updateAgencyChangesOnlyGivenFields() {
        UUID id = UUID.randomUUID();
        TravelAgency agency = new TravelAgency("1234567890", "SunTravel", "a@b.pl", "123", "Krakow");
        when(agencyRepo.findById(id)).thenReturn(Optional.of(agency));
        when(agencyRepo.save(agency)).thenReturn(agency);

        AgencyDto dto = service.updateAgency(id, new AgencyRequest(null, "MoonTravel", null, null, "Gdansk"));

        assertEquals("MoonTravel", dto.name());
        assertEquals("Gdansk", dto.address());
        assertEquals("a@b.pl", dto.email());
    }

    @Test
    void rejectsSecondPriceForSamePeriod() {
        UUID agencyId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();
        TravelAgency agency = new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow");
        TravelService massage = new TravelService("Masaż", "", "SPA", null, ServiceProvider.SPA, ServiceOption.MASSAGE);
        PriceListItem existing = new PriceListItem(agency, massage, VacationType.CRUISE_SHIP, new BigDecimal("250.00"), false,
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31), ServiceAvailability.PAID, 0);
        when(agencyRepo.findById(agencyId)).thenReturn(Optional.of(agency));
        when(serviceRepo.findById(serviceId)).thenReturn(Optional.of(massage));
        when(priceRepo.findByTravelAgencyIdAndServiceIdAndVacationType(any(), any(), any())).thenReturn(List.of(existing));

        assertThrows(IllegalStateException.class, () -> service.createPrice(new PriceRequest(agencyId, serviceId,
                VacationType.CRUISE_SHIP, new BigDecimal("300.00"), LocalDate.of(2027, 6, 1), null, null, null)));


        when(priceRepo.save(any(PriceListItem.class))).thenAnswer(inv -> inv.getArgument(0));
        PriceDetailsDto nextYear = service.createPrice(new PriceRequest(agencyId, serviceId, VacationType.CRUISE_SHIP,
                new BigDecimal("300.00"), LocalDate.of(2028, 1, 1), LocalDate.of(2028, 12, 31), null, null));
        assertEquals(LocalDate.of(2028, 1, 1), nextYear.validFrom());
    }
}
