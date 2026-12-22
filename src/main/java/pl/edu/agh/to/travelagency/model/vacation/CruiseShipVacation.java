package pl.edu.agh.to.travelagency.model.vacation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "vacation_cruise_ship")
@DiscriminatorValue("CRUISE_SHIP")
public class CruiseShipVacation extends Vacation {

    public static final BigDecimal DEFAULT_WALLET_LIMIT = new BigDecimal("1000.00");

    private BigDecimal passengerWalletLimit = DEFAULT_WALLET_LIMIT;

    protected CruiseShipVacation() {
        super();
    }

    public CruiseShipVacation(String offeringName, String location, LocalDate startDate, LocalDate endDate) {
        this(offeringName, location, startDate, endDate, DEFAULT_WALLET_LIMIT);
    }

    public CruiseShipVacation(String offeringName, String location, LocalDate startDate, LocalDate endDate,
                              BigDecimal passengerWalletLimit) {
        super(offeringName, location, startDate, endDate);
        setPassengerWalletLimit(passengerWalletLimit);
    }

    @Override
    public VacationType getVacationType() {
        return VacationType.CRUISE_SHIP;
    }

    @Override
    public BigDecimal getPassengerWalletLimit() {
        return passengerWalletLimit != null ? passengerWalletLimit : BigDecimal.ZERO;
    }

    public void setPassengerWalletLimit(BigDecimal passengerWalletLimit) {
        Objects.requireNonNull(passengerWalletLimit);
        if (passengerWalletLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("passengerWalletLimit cannot be negative");
        }
        this.passengerWalletLimit = passengerWalletLimit;
    }
}
