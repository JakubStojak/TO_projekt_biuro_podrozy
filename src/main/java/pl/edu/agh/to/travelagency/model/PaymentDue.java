package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
public class PaymentDue {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @OneToOne(optional = false)
    @JoinColumn(name = "contract_id", unique = true)
    private Contract contract;
    private BigDecimal baseAmount;
    private BigDecimal extraServicesAmount;
    private BigDecimal walletCoveredAmount = BigDecimal.ZERO;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private LocalDate dueDate;
    private String paymentStatus;

    protected PaymentDue() {}

    public PaymentDue(Contract contract, BigDecimal baseAmount, BigDecimal extraServicesAmount,
                      BigDecimal paidAmount, LocalDate dueDate, String paymentStatus) {
        this.contract = contract;
        this.baseAmount = baseAmount;
        this.extraServicesAmount = extraServicesAmount;
        this.totalAmount = baseAmount.add(extraServicesAmount);
        this.paidAmount = paidAmount;
        this.dueDate = dueDate;
        this.paymentStatus = paymentStatus;
    }

    public UUID getId() { return id; }

    public Contract getContract() { return contract; }

    public BigDecimal getBaseAmount() { return baseAmount != null ? baseAmount : BigDecimal.ZERO; }

    public BigDecimal getExtraServicesAmount() { return extraServicesAmount != null ? extraServicesAmount : BigDecimal.ZERO; }

    public BigDecimal getWalletCoveredAmount() { return walletCoveredAmount != null ? walletCoveredAmount : BigDecimal.ZERO; }

    public BigDecimal getTotalAmount() { return totalAmount; }

    public BigDecimal getPaidAmount() { return paidAmount; }

    public LocalDate getDueDate() { return dueDate; }

    public String getPaymentStatus() { return paymentStatus; }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount != null ? baseAmount.max(BigDecimal.ZERO) : BigDecimal.ZERO;
        updateExtraServices(getExtraServicesAmount(), getWalletCoveredAmount());
    }

    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public void updateExtraServices(BigDecimal grossExtraServicesAmount, BigDecimal walletCoveredAmount) {
        BigDecimal gross = grossExtraServicesAmount != null ? grossExtraServicesAmount.max(BigDecimal.ZERO) : BigDecimal.ZERO;
        BigDecimal covered = walletCoveredAmount != null ? walletCoveredAmount.max(BigDecimal.ZERO).min(gross) : BigDecimal.ZERO;
        this.extraServicesAmount = gross;
        this.walletCoveredAmount = covered;
        this.totalAmount = getBaseAmount().add(gross.subtract(covered).max(BigDecimal.ZERO));
    }
}