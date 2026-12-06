package pl.edu.agh.to.travelagency.model.vacation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "vacation_all_inclusive")
@DiscriminatorValue("ALL_INCLUSIVE")
public class AllInclusiveVacation extends Vacation {

    protected AllInclusiveVacation() {
        super();
    }

    public AllInclusiveVacation(String offeringName, LocalDate startDate, LocalDate endDate) {
        super(offeringName, startDate, endDate);
    }

    @Override
    public VacationType getVacationType() {
        return VacationType.ALL_INCLUSIVE;
    }
}
