package pl.edu.agh.to.travelagency.model;

import org.junit.jupiter.api.Test;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.AllInclusiveVacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelUpdatesTest {

    @Test
    void changingBaseAmountRecalculatesTotal() {
        Contract contract = new Contract(
                new Client(new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1)), "j@o2.pl", "1", "Krakow"),
                new TravelAgency("1234567890", "SunTravel", "a@b.pl", "1", "Krakow"), "UM/1",
                new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10)));
        PaymentDue payment = new PaymentDue(contract, new BigDecimal("3000.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, LocalDate.of(2027, 2, 1), "UNPAID");
        payment.updateExtraServices(new BigDecimal("500.00"), new BigDecimal("200.00"));

        payment.setBaseAmount(new BigDecimal("4000.00"));

        // 4000 + 500 usług - 200 z portfela
        assertEquals(0, payment.getTotalAmount().compareTo(new BigDecimal("4300.00")));
    }

    @Test
    void missingProviderIsFilledBeforeSave() {
        TravelService fromOption = new TravelService("Lot", "", "Transport", null, ServiceProvider.HOTEL, ServiceOption.FLIGHT);
        fromOption.setServiceOption(ServiceOption.FLIGHT);
        TravelService custom = new TravelService("Kajaki", "", "Atrakcje", null, ServiceProvider.SPA);

        setProvider(fromOption, null);
        setProvider(custom, null);
        fromOption.fillMissingProvider();
        custom.fillMissingProvider();

        assertEquals(ServiceProvider.AIRLINE, fromOption.getServiceProvider());
        assertEquals(ServiceProvider.LOCAL_TOUR_COMPANY, custom.getServiceProvider());
    }

    @Test
    void externalProvidersAreTheSameForMatrixAndCustomServices() {
        TravelService excursion = new TravelService("Wycieczka", "", "Atrakcje", null, ServiceProvider.HOTEL, ServiceOption.EXCURSIONS);
        TravelService kayaks = new TravelService("Kajaki", "", "Atrakcje", null, ServiceProvider.LOCAL_TOUR_COMPANY);
        TravelService spa = new TravelService("Sauna", "", "SPA", null, ServiceProvider.SPA);

        assertTrue(excursion.isExternalFor(VacationType.CRUISE_SHIP));
        assertTrue(kayaks.isExternalFor(VacationType.ALL_INCLUSIVE));
        assertFalse(spa.isExternalFor(VacationType.CRUISE_SHIP));
        assertTrue(spa.isExternalFor(VacationType.DYNAMIC_PACKAGING));
    }

    private static void setProvider(TravelService service, ServiceProvider provider) {
        try {
            var field = TravelService.class.getDeclaredField("serviceProvider");
            field.setAccessible(true);
            field.set(service, provider);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
