package pl.edu.agh.to.travelagency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.travelagency.dto.AvailableServiceDto;
import pl.edu.agh.to.travelagency.dto.ContractDetailsDto;
import pl.edu.agh.to.travelagency.dto.ServiceOptionDto;
import pl.edu.agh.to.travelagency.dto.ServiceOrderRequest;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.CruiseShipVacation;
import pl.edu.agh.to.travelagency.model.vacation.DynamicPackagingVacation;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.ContractRepository;
import pl.edu.agh.to.travelagency.repository.ContractServiceItemRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContractOrderServiceTest {

    @Mock private ContractRepository contractRepo;
    @Mock private ContractServiceItemRepository itemRepo;
    @Mock private ContractServiceManager contractServiceManager;

    private ContractOrderService service;
    private final UUID contractId = UUID.randomUUID();
    private TravelAgency agency;
    private Client client;

    @BeforeEach
    void setUp() {
        service = new ContractOrderService(contractRepo, itemRepo, contractServiceManager);
        agency = new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow");
        client = new Client(new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1)), "j@o2.pl", "1", "Krakow");
    }

    private Contract contractWith(Vacation vacation) {
        Contract contract = new Contract(client, agency, "UM/1", vacation, LocalDate.of(2027, 1, 1));
        contract.getParticipants().add(client.getPerson());
        when(contractRepo.findById(contractId)).thenReturn(Optional.of(contract));
        return contract;
    }

    private static TravelService service(ServiceOption option) {
        return new TravelService(option.getDisplayName(), "", option.getCategory(), null, option.getDefaultProvider(), option);
    }

    @Test
    void detailsShowWalletUsageAndProviders() {
        Contract contract = contractWith(new CruiseShipVacation("Rejs", "Genua", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8)));
        ContractServiceItem massage = new ContractServiceItem(contract, service(ServiceOption.MASSAGE), 3, true,
                new BigDecimal("750.00"), LocalDate.of(2027, 8, 2));
        massage.setWalletCoveredAmount(new BigDecimal("750.00"));
        ContractServiceItem shop = new ContractServiceItem(contract, service(ServiceOption.SHOP), 3, true,
                new BigDecimal("450.00"), LocalDate.of(2027, 8, 3));
        shop.setWalletCoveredAmount(new BigDecimal("250.00"));
        PaymentDue payment = new PaymentDue(contract, new BigDecimal("5000.00"), BigDecimal.ZERO, BigDecimal.ZERO,
                LocalDate.of(2027, 2, 1), "UNPAID");
        payment.updateExtraServices(new BigDecimal("1200.00"), new BigDecimal("1000.00"));
        contract.setPaymentDue(payment);
        when(itemRepo.findByContractId(any())).thenReturn(List.of(shop, massage));

        ContractDetailsDto dto = service.getDetails(contractId);

        assertEquals(2, dto.services().size());
        assertEquals("Masaż", dto.services().get(0).service());
        assertEquals(ServiceProvider.SHIP, dto.services().get(1).provider());
        assertEquals(0, dto.services().get(1).outOfPocket().compareTo(new BigDecimal("200.00")));
        assertEquals(0, dto.walletUsed().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, dto.walletRemaining().compareTo(BigDecimal.ZERO));
        assertEquals(0, dto.totalAmount().compareTo(new BigDecimal("5200.00")));
    }

    @Test
    void rejectsServiceDateOutsideVacation() {
        contractWith(new CruiseShipVacation("Rejs", "Genua", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8)));

        assertThrows(IllegalArgumentException.class, () -> service.orderService(contractId,
                new ServiceOrderRequest(UUID.randomUUID(), 1, LocalDate.of(2027, 9, 1))));
        verify(contractServiceManager, never()).addServiceToContract(any(), any(), anyInt(), any());
    }

    @Test
    void orderGoesThroughServiceManager() {
        contractWith(new CruiseShipVacation("Rejs", "Genua", LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 8)));
        UUID serviceId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2027, 8, 2);

        ContractDetailsDto dto = service.orderService(contractId, new ServiceOrderRequest(serviceId, 2, day));

        verify(contractServiceManager).addServiceToContract(contractId, serviceId, 2, day);
        assertEquals("UM/1", dto.contractNumber());
    }

    @Test
    void availableServicesInDynamicPackagingAreExternal() {
        contractWith(new DynamicPackagingVacation("Dyn", "Malaga", LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7)));
        PriceListItem hotel = new PriceListItem(agency, service(ServiceOption.ACCOMMODATION), VacationType.DYNAMIC_PACKAGING,
                new BigDecimal("1500.00"), false, null, null, ServiceAvailability.OPTIONAL, 0);
        when(contractServiceManager.getAvailablePriceListItems(contractId)).thenReturn(List.of(hotel));

        List<AvailableServiceDto> result = service.getAvailableServices(contractId);

        assertEquals(1, result.size());
        assertEquals(ServiceProvider.HOTEL, result.get(0).provider());
        assertTrue(result.get(0).external());
    }

    @Test
    void serviceOptionsFollowMatrix() {
        List<ServiceOptionDto> options = service.getServiceOptions(VacationType.DYNAMIC_PACKAGING);

        assertEquals(6, options.size());
        assertTrue(options.stream().allMatch(ServiceOptionDto::external));
        assertTrue(options.stream().noneMatch(o -> o.option() == ServiceOption.SNACKS));
    }
}
