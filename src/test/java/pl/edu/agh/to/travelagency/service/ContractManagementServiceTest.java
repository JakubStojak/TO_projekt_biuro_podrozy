package pl.edu.agh.to.travelagency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.travelagency.dto.ContractRequest;
import pl.edu.agh.to.travelagency.dto.ContractSummaryDto;
import pl.edu.agh.to.travelagency.dto.ContractUpdateRequest;
import pl.edu.agh.to.travelagency.dto.ServiceOrderRequest;
import pl.edu.agh.to.travelagency.model.Contract;
import pl.edu.agh.to.travelagency.model.PaymentDue;
import pl.edu.agh.to.travelagency.model.TravelAgency;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;
import pl.edu.agh.to.travelagency.model.vacation.DynamicPackagingVacation;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContractManagementServiceTest {

    @Mock private ContractRepository contractRepo;
    @Mock private ClientRepository clientRepo;
    @Mock private TravelAgencyRepository agencyRepo;
    @Mock private VacationRepository vacationRepo;
    @Mock private PersonRepository personRepo;
    @Mock private PaymentDueRepository paymentRepo;
    @Mock private ContractServiceManager contractServiceManager;

    private ContractManagementService service;

    private final UUID clientId = UUID.randomUUID();
    private final UUID agencyId = UUID.randomUUID();
    private final UUID vacationId = UUID.randomUUID();
    private final UUID annaId = UUID.randomUUID();

    private TravelAgency agency;
    private Client client;
    private Person anna;
    private Contract saved;

    @BeforeEach
    void setUp() {
        service = new ContractManagementService(contractRepo, clientRepo, agencyRepo, vacationRepo,
                personRepo, paymentRepo, contractServiceManager);
        agency = new TravelAgency("1234567890", "SunTravel", "a@b.pl", "123456789", "Krakow");
        Person jan = new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1));
        client = new Client(jan, "jan@o2.pl", "500600700", "Krakow");
        anna = new Person("92020254321", "Anna", "Kowalska", LocalDate.of(1992, 2, 2));
    }

    private void stubCreate(Vacation vacation) {
        when(contractRepo.existsByContractNumber("UM/1")).thenReturn(false);
        when(contractRepo.existsByVacationId(vacationId)).thenReturn(false);
        when(clientRepo.findById(clientId)).thenReturn(Optional.of(client));
        when(agencyRepo.findById(agencyId)).thenReturn(Optional.of(agency));
        when(vacationRepo.findById(vacationId)).thenReturn(Optional.of(vacation));
    }

    private void stubSave() {
        when(contractRepo.save(any(Contract.class))).thenAnswer(inv -> {
            saved = inv.getArgument(0);
            return saved;
        });
        when(contractRepo.findById(any())).thenAnswer(inv -> Optional.ofNullable(saved));
        when(paymentRepo.save(any(PaymentDue.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createsContractWithClientAsParticipantAndPayment() {
        stubCreate(new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10)));
        stubSave();
        when(personRepo.findById(annaId)).thenReturn(Optional.of(anna));

        ContractSummaryDto dto = service.createContract(new ContractRequest("UM/1", clientId, agencyId, vacationId,
                LocalDate.of(2027, 1, 10), null, List.of(annaId), new BigDecimal("3500.00"), null, null));

        assertEquals("UM/1", dto.contractNumber());
        assertEquals(List.of("Anna Kowalska", "Jan Kowalski"), dto.participants());
        assertEquals(0, dto.totalAmount().compareTo(new BigDecimal("3500.00")));
        assertEquals("ACTIVE", dto.status());
        assertEquals("UNPAID", dto.paymentStatus());
        assertEquals(LocalDate.of(2027, 1, 24), saved.getPaymentDue().getDueDate());
        verify(contractServiceManager, never()).addServiceToContract(any(), any(), anyInt(), any());
    }

    @Test
    void rejectsDynamicPackagingWithoutServices() {
        stubCreate(new DynamicPackagingVacation("Hiszpania", "Malaga", LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7)));

        assertThrows(IllegalArgumentException.class, () -> service.createContract(new ContractRequest(
                "UM/1", clientId, agencyId, vacationId, null, null, null, BigDecimal.ZERO, null, List.of())));
        verify(contractRepo, never()).save(any());
    }

    @Test
    void ordersInitialServicesThroughServiceManager() {
        stubCreate(new DynamicPackagingVacation("Hiszpania", "Malaga", LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 7)));
        stubSave();
        UUID flightId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2027, 5, 1);

        service.createContract(new ContractRequest("UM/1", clientId, agencyId, vacationId, null, null, null,
                BigDecimal.ZERO, null, List.of(new ServiceOrderRequest(flightId, 2, day))));

        verify(contractServiceManager).addServiceToContract(any(), eq(flightId), eq(2), eq(day));
    }

    @Test
    void rejectsDuplicateContractNumberAndUsedVacation() {
        when(contractRepo.existsByContractNumber("UM/1")).thenReturn(true);
        ContractRequest req = new ContractRequest("UM/1", clientId, agencyId, vacationId,
                null, null, null, null, null, null);
        assertThrows(IllegalStateException.class, () -> service.createContract(req));

        when(contractRepo.existsByContractNumber("UM/1")).thenReturn(false);
        when(contractRepo.existsByVacationId(vacationId)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.createContract(req));
    }

    @Test
    void updateChangesParticipantsAndBaseAmountAndRecalculates() {
        Vacation vacation = new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10));
        Contract contract = new Contract(client, agency, "UM/1", vacation, LocalDate.of(2027, 1, 10));
        contract.getParticipants().add(client.getPerson());
        PaymentDue payment = new PaymentDue(contract, new BigDecimal("3000.00"), new BigDecimal("300.00"),
                BigDecimal.ZERO, LocalDate.of(2027, 2, 1), "UNPAID");
        contract.setPaymentDue(payment);
        UUID contractId = UUID.randomUUID();

        when(contractRepo.findById(contractId)).thenReturn(Optional.of(contract));
        when(personRepo.findById(annaId)).thenReturn(Optional.of(anna));
        when(paymentRepo.findByContractId(contractId)).thenReturn(Optional.of(payment));

        ContractSummaryDto dto = service.updateContract(contractId, new ContractUpdateRequest(
                null, null, "CONFIRMED", List.of(annaId), new BigDecimal("4000.00"), null));

        assertEquals(2, dto.participants().size());
        assertEquals("CONFIRMED", dto.status());
        assertEquals(0, payment.getTotalAmount().compareTo(new BigDecimal("4300.00")));
        verify(contractServiceManager).recalculateContractPayments(contractId);
    }
}
