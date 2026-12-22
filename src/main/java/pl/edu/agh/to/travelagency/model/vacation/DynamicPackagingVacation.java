package pl.edu.agh.to.travelagency.model.vacation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "vacation_dynamic")
@DiscriminatorValue("DYNAMIC_PACKAGING")
public class DynamicPackagingVacation extends Vacation {

    protected DynamicPackagingVacation() {
        super();
    }

    public DynamicPackagingVacation(String offeringName, String location, LocalDate startDate, LocalDate endDate) {
        super(offeringName, location, startDate, endDate);
    }

    @Override
    public VacationType getVacationType() {
        return VacationType.DYNAMIC_PACKAGING;
    }

    @Override
    public boolean requiresAtLeastOneService() {
        return true;
    }
}
