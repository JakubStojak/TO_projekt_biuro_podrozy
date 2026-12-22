package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
public class PriceListItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false)
    private TravelAgency travelAgency;
    @ManyToOne
    private TravelService service;
    @Enumerated(EnumType.STRING)
    private VacationType vacationType;
    private BigDecimal unitPrice;
    private boolean isIncludedInPackage;
    private LocalDate validFrom;
    private LocalDate validTo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceAvailability availability;
    private int includedDailyLimit;

    protected PriceListItem() {}

    public PriceListItem(TravelAgency travelAgency, TravelService service, VacationType vacationType,
                         BigDecimal unitPrice, boolean isIncludedInPackage, LocalDate validFrom, LocalDate validTo,
                         ServiceAvailability availability,  int includedDailyLimit) {
        this.travelAgency = travelAgency;
        this.service = service;
        this.vacationType = vacationType;
        this.unitPrice = unitPrice;
        this.isIncludedInPackage = isIncludedInPackage;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.availability = availability;
        this.includedDailyLimit = includedDailyLimit;
    }

    public UUID getId() { return id; }

    public TravelAgency getTravelAgency() { return travelAgency; }

    public TravelService getService() { return service; }

    public VacationType getVacationType() { return vacationType; }

    public BigDecimal getUnitPrice() { return unitPrice; }

    public boolean isIncludedInPackage() { return isIncludedInPackage; }

    public ServiceAvailability getAvailability() {
        return availability;
    }

    public void setAvailability(ServiceAvailability availability) {
        this.availability = Objects.requireNonNull(availability);
    }

    public int getIncludedDailyLimit() {
        return includedDailyLimit;
    }

    public void setIncludedDailyLimit(int includedDailyLimit) {
        this.includedDailyLimit = includedDailyLimit;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = Objects.requireNonNull(unitPrice);
    }

    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }

    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }

    public boolean isOrderable() {
        return availability != ServiceAvailability.NOT_APPLICABLE;
    }

    public boolean isApplicableOn(LocalDate date) {
        if (date == null) {
            return true;
        }
        boolean afterStart = validFrom == null || !date.isBefore(validFrom);
        boolean beforeEnd = validTo == null || !date.isAfter(validTo);
        return afterStart && beforeEnd;
    }
}