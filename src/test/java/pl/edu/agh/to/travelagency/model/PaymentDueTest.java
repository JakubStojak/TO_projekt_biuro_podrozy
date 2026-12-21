package pl.edu.agh.to.travelagency.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PaymentDueTest {

    private PaymentDue payment;

    @BeforeEach
    void setUp() {
        Contract contract = new Contract(
                new Client(new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1)), "j@o2.pl", "1", "Krakow"),
                new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow"), "UM/1",
                new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10)));
        payment = new PaymentDue(contract, new BigDecimal("3000.00"), BigDecimal.ZERO, BigDecimal.ZERO,
                LocalDate.of(2027, 2, 1), PaymentDue.UNPAID);
    }

    @Test
    void paymentsChangeStatus() {
        payment.registerPayment(new BigDecimal("1000.00"));
        assertEquals(PaymentDue.PARTIALLY_PAID, payment.getPaymentStatus());
        assertEquals(0, payment.getRemainingAmount().compareTo(new BigDecimal("2000.00")));

        payment.registerPayment(new BigDecimal("2000.00"));
        assertEquals(PaymentDue.PAID, payment.getPaymentStatus());
        assertEquals(0, payment.getRemainingAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void rejectsZeroAndOverpayment() {
        assertThrows(IllegalArgumentException.class, () -> payment.registerPayment(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> payment.registerPayment(new BigDecimal("3000.01")));
        assertEquals(PaymentDue.UNPAID, payment.getPaymentStatus());
    }

    @Test
    void newServiceAfterFullPaymentMakesItPartial() {
        payment.registerPayment(new BigDecimal("3000.00"));
        payment.updateExtraServices(new BigDecimal("300.00"), BigDecimal.ZERO);

        assertEquals(PaymentDue.PARTIALLY_PAID, payment.getPaymentStatus());
        assertEquals(0, payment.getRemainingAmount().compareTo(new BigDecimal("300.00")));
    }

    @Test
    void overdueOnlyAfterDueDateWhenSomethingIsLeft() {
        assertFalse(payment.isOverdue(LocalDate.of(2027, 2, 1)));
        assertTrue(payment.isOverdue(LocalDate.of(2027, 2, 2)));
        payment.registerPayment(new BigDecimal("3000.00"));
        assertFalse(payment.isOverdue(LocalDate.of(2027, 2, 2)));
    }
}
