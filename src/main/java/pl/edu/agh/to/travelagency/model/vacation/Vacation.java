package pl.edu.agh.to.travelagency.model.vacation;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "vacation")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "vacation_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Vacation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID id;

    protected String offeringName;
    protected String location;
    protected LocalDate startDate;
    protected LocalDate endDate;

    protected Vacation() {}

    protected Vacation(String offeringName, String location, LocalDate startDate, LocalDate endDate) {
        this.offeringName = Objects.requireNonNull(offeringName);
        this.location = Objects.requireNonNull(location);
        this.startDate = Objects.requireNonNull(startDate);
        this.endDate = Objects.requireNonNull(endDate);
    }

    public UUID getId() {
        return id;
    }

    public String getOfferingName() {
        return offeringName;
    }

    public void setOfferingName(String offeringName) {
        this.offeringName = offeringName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public abstract VacationType getVacationType();

    public BigDecimal getPassengerWalletLimit() {
        return BigDecimal.ZERO;
    }

    public boolean requiresAtLeastOneService() {
        return false;
    }

    public String getLocation() { return location; }

    public void setLocation(String location) { this.location = location; }
}
