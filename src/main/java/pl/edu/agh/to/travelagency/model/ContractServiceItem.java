package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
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
    private LocalDate serviceDate;
    private BigDecimal walletCoveredAmount = BigDecimal.ZERO;

    protected ContractServiceItem() {}

    public ContractServiceItem(Contract contract, TravelService service, int quantity, boolean isExtraPaid, BigDecimal recordedPrice) {
        this(contract, service, quantity, isExtraPaid, recordedPrice, null);
    }

    public ContractServiceItem(Contract contract, TravelService service, int quantity, boolean isExtraPaid,
                               BigDecimal recordedPrice, LocalDate serviceDate) {
        this.contract = contract;
        this.service = service;
        this.quantity = quantity;
        this.isExtraPaid = isExtraPaid;
        this.recordedPrice = recordedPrice;
        this.serviceDate = serviceDate;
    }

    public UUID getId() { return id; }

    public Contract getContract() { return contract; }

    public TravelService getService() { return service; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isExtraPaid() { return isExtraPaid; }

    public void setExtraPaid(boolean extraPaid) { isExtraPaid = extraPaid; }

    public BigDecimal getRecordedPrice() { return recordedPrice; }

    public void setRecordedPrice(BigDecimal recordedPrice) { this.recordedPrice = recordedPrice; }

    public LocalDate getServiceDate() { return serviceDate; }

    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }

    public BigDecimal getWalletCoveredAmount() {
        return walletCoveredAmount != null ? walletCoveredAmount : BigDecimal.ZERO;
    }

    public void setWalletCoveredAmount(BigDecimal walletCoveredAmount) {
        this.walletCoveredAmount = walletCoveredAmount != null ? walletCoveredAmount : BigDecimal.ZERO;
    }

    public BigDecimal getOutOfPocketAmount() {
        if (!isExtraPaid || recordedPrice == null) {
            return BigDecimal.ZERO;
        }
        return recordedPrice.subtract(getWalletCoveredAmount()).max(BigDecimal.ZERO);
    }
}