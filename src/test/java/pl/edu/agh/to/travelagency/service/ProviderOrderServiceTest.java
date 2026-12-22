package pl.edu.agh.to.travelagency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.travelagency.dto.ProviderOrderDto;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;
import pl.edu.agh.to.travelagency.model.vacation.CruiseShipVacation;
import pl.edu.agh.to.travelagency.model.vacation.DynamicPackagingVacation;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.repository.ContractRepository;
import pl.edu.agh.to.travelagency.repository.ContractServiceItemRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProviderOrderServiceTest {

    @Mock private ContractRepository contractRepo;
    @Mock private ContractServiceItemRepository itemRepo;

    private ProviderOrderService service;
    private Contract allInclusive;
    private Contract cruise;
    private Contract dynamic;

    @BeforeEach
    void setUp() {
        service = new ProviderOrderService(contractRepo, itemRepo);
        allInclusive = contract("UM/1", new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10)));
        cruise = contract("UM/2", new CruiseShipVacation("Rejs", "Genua", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8)));
        dynamic = contract("UM/3", new DynamicPackagingVacation("Dyn", "Malaga", LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7)));
        when(contractRepo.findAll()).thenReturn(List.of(allInclusive, cruise, dynamic));
    }

    private static Contract contract(String number, Vacation vacation) {
        Person jan = new Person("p-" + number, "Jan", "Kowalski", LocalDate.of(1990, 1, 1));
        Contract c = new Contract(new Client(jan, "j@o2.pl", "1", "Krakow"),
                new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow"), number, vacation);
        c.getParticipants().add(jan);
        c.getParticipants().add(new Person("q-" + number, "Anna", "Kowalska", LocalDate.of(1992, 2, 2)));
        return c;
    }

    private static ContractServiceItem item(Contract c, ServiceOption option, int quantity, LocalDate date) {
        TravelService s = new TravelService(option.getDisplayName(), "", option.getCategory(), null, option.getDefaultProvider(), option);
        return new ContractServiceItem(c, s, quantity, true, new BigDecimal("100.00"), date);
    }

    @Test
    void airlineSeesFlightsIncludedInAllInclusiveAndOrderedOnes() {
        when(itemRepo.findAll()).thenReturn(List.of(item(dynamic, ServiceOption.FLIGHT, 2, null)));

        List<ProviderOrderDto> orders = service.getOrders(ServiceProvider.AIRLINE);

        assertEquals(2, orders.size());
        ProviderOrderDto dynamicFlight = orders.get(0);
        assertEquals("UM/3", dynamicFlight.contractNumber());
        assertFalse(dynamicFlight.includedInPackage());
        assertEquals(LocalDate.of(2027, 5, 1), dynamicFlight.dateFrom());
        ProviderOrderDto packageFlight = orders.get(1);
        assertEquals("UM/1", packageFlight.contractNumber());
        assertTrue(packageFlight.includedInPackage());
        assertEquals(2, packageFlight.quantity());
    }

    @Test
    void insurerGetsAllPackagesWithInsuranceIncluded() {
        when(itemRepo.findAll()).thenReturn(List.of());

        List<ProviderOrderDto> orders = service.getOrders(ServiceProvider.INSURER);

        assertEquals(List.of("UM/1", "UM/2"), orders.stream().map(ProviderOrderDto::contractNumber).sorted().toList());
    }

    @Test
    void internalServicesAreNotSentToProviders() {
        when(itemRepo.findAll()).thenReturn(List.of(
                item(cruise, ServiceOption.MASSAGE, 1, LocalDate.of(2027, 8, 3)),
                item(dynamic, ServiceOption.ACCOMMODATION, 6, null),
                item(cruise, ServiceOption.EXCURSIONS, 2, LocalDate.of(2027, 8, 4))));

        assertTrue(service.getOrders(ServiceProvider.SPA).isEmpty());
        assertEquals(1, service.getOrders(ServiceProvider.HOTEL).size());
        List<ProviderOrderDto> tours = service.getOrders(ServiceProvider.LOCAL_TOUR_COMPANY);
        assertEquals(1, tours.size());
        assertEquals(LocalDate.of(2027, 8, 4), tours.get(0).dateTo());
        assertEquals("Jan Kowalski", tours.get(0).client());
    }
}
