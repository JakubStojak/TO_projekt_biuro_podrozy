package pl.edu.agh.to.travelagency.model.vacation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "vacation_cruise_ship")
@DiscriminatorValue("CRUISE_SHIP")
public class CruiseShipVacation extends Vacation {

    protected CruiseShipVacation() {
        super();
    }

    public CruiseShipVacation(String offeringName, String location, LocalDate startDate, LocalDate endDate) {
        super(offeringName, location, startDate, endDate);
    }

    @Override
    public VacationType getVacationType() {
        return VacationType.CRUISE_SHIP;
    }
}
