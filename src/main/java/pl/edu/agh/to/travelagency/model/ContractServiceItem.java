package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "contract_service")
public class ContractServiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false)
    private Contract contract;
    @ManyToOne(optional = false)
    private TravelService service;
    private int quantity;
    private boolean isExtraPaid;
    private BigDecimal recordedPrice;

    protected ContractServiceItem() {}

    public ContractServiceItem(Contract contract, TravelService service, int quantity, boolean isExtraPaid, BigDecimal recordedPrice) {
        this.contract = contract;
        this.service = service;
        this.quantity = quantity;
        this.isExtraPaid = isExtraPaid;
        this.recordedPrice = recordedPrice;
    }

    public UUID getId() { return id; }

    public Contract getContract() { return contract; }

    public TravelService getService() { return service; }

    public int getQuantity() { return quantity; }

    public boolean isExtraPaid() { return isExtraPaid; }

    public BigDecimal getRecordedPrice() { return recordedPrice; }
}