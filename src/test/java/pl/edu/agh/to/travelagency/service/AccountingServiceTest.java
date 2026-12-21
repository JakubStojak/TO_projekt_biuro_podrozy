package pl.edu.agh.to.travelagency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.travelagency.dto.AccountingEntryDto;
import pl.edu.agh.to.travelagency.dto.AccountingSummaryDto;
import pl.edu.agh.to.travelagency.dto.PaymentRequest;
import pl.edu.agh.to.travelagency.model.Contract;
import pl.edu.agh.to.travelagency.model.PaymentDue;
import pl.edu.agh.to.travelagency.model.PaymentRecord;
import pl.edu.agh.to.travelagency.model.TravelAgency;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;
import pl.edu.agh.to.travelagency.repository.PaymentDueRepository;
import pl.edu.agh.to.travelagency.repository.PaymentRecordRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountingServiceTest {

    @Mock private PaymentDueRepository paymentRepo;
    @Mock private PaymentRecordRepository recordRepo;

    private AccountingService service;
    private final LocalDate today = LocalDate.of(2027, 3, 1);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        service = new AccountingService(paymentRepo, recordRepo, clock);
    }

    private static PaymentDue payment(String number, String base, LocalDate dueDate) {
        Contract contract = new Contract(
                new Client(new Person("p-" + number, "Jan", "Kowalski", LocalDate.of(1990, 1, 1)), "j@o2.pl", "1", "Krakow"),
                new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow"), number,
                new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10)));
        return new PaymentDue(contract, new BigDecimal(base), BigDecimal.ZERO, BigDecimal.ZERO, dueDate, PaymentDue.UNPAID);
    }

    @Test
    void registersPaymentAndKeepsHistory() {
        UUID contractId = UUID.randomUUID();
        PaymentDue due = payment("UM/1", "3000.00", LocalDate.of(2027, 4, 1));
        when(paymentRepo.findByContractId(contractId)).thenReturn(Optional.of(due));
        when(paymentRepo.save(due)).thenReturn(due);

        AccountingEntryDto entry = service.registerPayment(contractId, new PaymentRequest(new BigDecimal("1000.00"), null, "przelew"));

        assertEquals(PaymentDue.PARTIALLY_PAID, entry.status());
        assertEquals(0, entry.remainingAmount().compareTo(new BigDecimal("2000.00")));
        verify(recordRepo).save(any(PaymentRecord.class));
    }

    @Test
    void wrongPaymentIsNotSaved() {
        UUID contractId = UUID.randomUUID();
        when(paymentRepo.findByContractId(contractId)).thenReturn(Optional.of(payment("UM/1", "100.00", today)));

        assertThrows(IllegalArgumentException.class,
                () -> service.registerPayment(contractId, new PaymentRequest(new BigDecimal("500.00"), null, null)));
        verify(recordRepo, never()).save(any());
    }

    @Test
    void contractWithoutPaymentIsNotFound() {
        UUID contractId = UUID.randomUUID();
        when(paymentRepo.findByContractId(contractId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.getHistory(contractId));
    }

    @Test
    void summaryCountsOverdueContracts() {
        PaymentDue late = payment("UM/1", "3000.00", LocalDate.of(2027, 2, 1));
        late.registerPayment(new BigDecimal("1000.00"));
        PaymentDue paid = payment("UM/2", "2000.00", LocalDate.of(2027, 2, 1));
        paid.registerPayment(new BigDecimal("2000.00"));
        PaymentDue future = payment("UM/3", "1500.00", LocalDate.of(2027, 5, 1));
        when(paymentRepo.findAll()).thenReturn(List.of(future, late, paid));

        AccountingSummaryDto summary = service.getSummary();

        assertEquals(3, summary.contracts());
        assertEquals(0, summary.totalDue().compareTo(new BigDecimal("6500.00")));
        assertEquals(0, summary.totalPaid().compareTo(new BigDecimal("3000.00")));
        assertEquals(0, summary.totalRemaining().compareTo(new BigDecimal("3500.00")));
        assertEquals(1, summary.overdueContracts());
        assertEquals(0, summary.overdueAmount().compareTo(new BigDecimal("2000.00")));
    }
}
