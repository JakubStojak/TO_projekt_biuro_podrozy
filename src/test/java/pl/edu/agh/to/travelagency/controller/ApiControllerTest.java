package pl.edu.agh.to.travelagency.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.edu.agh.to.travelagency.model.Contract;
import pl.edu.agh.to.travelagency.model.PaymentDue;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.*;
import pl.edu.agh.to.travelagency.service.CsvService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ApiControllerTest {

    @Mock
    private TravelAgencyRepository agencyRepo;

    @Mock
    private PersonRepository personRepo;

    @Mock
    private ClientRepository clientRepo;

    @Mock
    private TravelServiceRepository serviceRepo;

    @Mock
    private PriceListItemRepository priceRepo;

    @Mock
    private ContractRepository contractRepo;

    @Mock
    private PaymentDueRepository paymentRepo;

    @Mock
    private CsvService csvService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp(){
        ApiController controller = new ApiController(
                agencyRepo, personRepo, clientRepo, serviceRepo, priceRepo,
                contractRepo, paymentRepo, csvService
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void exportsCsv() throws Exception {
        mockMvc.perform(post("/api/csv/export"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
        verify(csvService).exportAll("csv_data");
    }

    @Test
    void importsCsv() throws Exception {
        mockMvc.perform(post("/api/csv/import"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
        verify(csvService).importAll("csv_data");
    }

    @Test
    void exportsCsvToSpecifiedDirectory() throws Exception {
        mockMvc.perform(post("/api/csv/export").param("dir", "test_data"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
        verify(csvService).exportAll("test_data");
    }

    @Test
    void retursClients() throws Exception {
        Person person = mock(Person.class);
        Client client = mock(Client.class);

        UUID clientId = UUID.randomUUID();

        when(client.getId()).thenReturn(clientId);
        when(client.getPerson()).thenReturn(person);
        when(person.getFullName()).thenReturn("Jan Kowalski");
        when(client.getEmail()).thenReturn("jan@example.com");
        when(client.getPhone()).thenReturn("123456789");
        when(client.getAddress()).thenReturn("Kraków");

        when(clientRepo.findAll()).thenReturn(List.of(client));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(clientId.toString()))
                .andExpect(jsonPath("$[0].fullName").value("Jan Kowalski"))
                .andExpect(jsonPath("$[0].email").value("jan@example.com"))
                .andExpect(jsonPath("$[0].phone").value("123456789"))
                .andExpect(jsonPath("$[0].address").value("Kraków"));

        verify(clientRepo).findAll();
    }

    @Test
    void returnsPayments() throws Exception {
        PaymentDue payment = mock(PaymentDue.class);
        Contract contract = mock(Contract.class);

        UUID paymentId = UUID.randomUUID();
        LocalDate dueDate = LocalDate.of(2027, 6, 30);

        when(payment.getId()).thenReturn(paymentId);
        when(payment.getContract()).thenReturn(contract);
        when(contract.getContractNumber()).thenReturn("UM/2026/001");
        when(payment.getTotalAmount()).thenReturn(new BigDecimal("2500.00"));
        when(payment.getPaidAmount()).thenReturn(new BigDecimal("1000.00"));
        when(payment.getDueDate()).thenReturn(dueDate);
        when(payment.getPaymentStatus()).thenReturn("PARTIALLY_PAID");

        when(paymentRepo.findAll()).thenReturn(List.of(payment));

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(paymentId.toString()))
                .andExpect(jsonPath("$[0].contractNumber").value("UM/2026/001"))
                .andExpect(jsonPath("$[0].totalAmount").value(2500.00))
                .andExpect(jsonPath("$[0].paidAmount").value(1000.00))
                .andExpect(jsonPath("$[0].dueDate").value("2027-06-30"))
                .andExpect(jsonPath("$[0].status").value("PARTIALLY_PAID"));

        verify(paymentRepo).findAll();
    }

    @Test
    void returnsContracts() throws Exception {
        Contract contract = mock(Contract.class);
        Vacation vacation = mock(Vacation.class);
        Client client = mock(Client.class);
        Person clientPerson = mock(Person.class);
        Person participant1 = mock(Person.class);
        Person participant2 = mock(Person.class);
        PaymentDue payment = mock(PaymentDue.class);

        when(contract.getContractNumber()).thenReturn("UM/2026/001");
        when(contract.getVacation()).thenReturn(vacation);
        when(vacation.getVacationType()).thenReturn(VacationType.ALL_INCLUSIVE);

        when(contract.getClient()).thenReturn(client);
        when(client.getPerson()).thenReturn(clientPerson);
        when(clientPerson.getFullName()).thenReturn("Jan Kowalski");

        when(participant1.getFullName()).thenReturn("Anna Kowalska");
        when(participant2.getFullName()).thenReturn("Piotr Nowak");

        when(contract.getParticipants()).thenReturn(
                Set.of(participant1, participant2)
        );

        when(contract.getPaymentDue()).thenReturn(payment);
        when(payment.getTotalAmount()).thenReturn(new BigDecimal("3500.00"));

        when(contractRepo.findAll()).thenReturn(List.of(contract));

        mockMvc.perform(get("/api/contracts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contractNumber").value("UM/2026/001"))
                .andExpect(jsonPath("$[0].vacationType").value("ALL_INCLUSIVE"))
                .andExpect(jsonPath("$[0].client").value("Jan Kowalski"))
                .andExpect(jsonPath("$[0].participants.length()").value(2))
                .andExpect(jsonPath("$[0].participants").isArray())
                .andExpect(jsonPath("$[0].totalAmount").value(3500.00));

        verify(contractRepo).findAll();
    }

    @Test
    void returnsZeroAmountWhenContractHasNoPayment() throws Exception {
        Contract contract = mock(Contract.class);
        Vacation vacation = mock(Vacation.class);
        Client client = mock(Client.class);
        Person clientPerson = mock(Person.class);

        when(contract.getContractNumber()).thenReturn("UM/2026/002");
        when(contract.getVacation()).thenReturn(vacation);
        when(vacation.getVacationType()).thenReturn(VacationType.CRUISE_SHIP);

        when(contract.getClient()).thenReturn(client);
        when(client.getPerson()).thenReturn(clientPerson);
        when(clientPerson.getFullName()).thenReturn("Anna Nowak");

        when(contract.getParticipants()).thenReturn(Set.of());
        when(contract.getPaymentDue()).thenReturn(null);

        when(contractRepo.findAll()).thenReturn(List.of(contract));

        mockMvc.perform(get("/api/contracts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contractNumber").value("UM/2026/002"))
                .andExpect(jsonPath("$[0].totalAmount").value(0));

        verify(contractRepo).findAll();
    }
}