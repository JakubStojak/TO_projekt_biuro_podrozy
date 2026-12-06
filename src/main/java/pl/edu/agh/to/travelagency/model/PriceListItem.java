package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    protected PriceListItem() {}

    public PriceListItem(TravelAgency travelAgency, TravelService service, VacationType vacationType,
                         BigDecimal unitPrice, boolean isIncludedInPackage, LocalDate validFrom, LocalDate validTo) {
        this.travelAgency = travelAgency;
        this.service = service;
        this.vacationType = vacationType;
        this.unitPrice = unitPrice;
        this.isIncludedInPackage = isIncludedInPackage;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public UUID getId() { return id; }

    public TravelAgency getTravelAgency() { return travelAgency; }

    public TravelService getService() { return service; }

    public VacationType getVacationType() { return vacationType; }

    public BigDecimal getUnitPrice() { return unitPrice; }

    public boolean isIncludedInPackage() { return isIncludedInPackage; }
}