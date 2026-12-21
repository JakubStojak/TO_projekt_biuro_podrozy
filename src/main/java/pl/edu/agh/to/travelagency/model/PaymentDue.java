package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class PaymentDue {
    public static final String UNPAID = "UNPAID";
    public static final String PARTIALLY_PAID = "PARTIALLY_PAID";
    public static final String PAID = "PAID";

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

    @OneToMany(mappedBy = "paymentDue", cascade = CascadeType.REMOVE)
    private List<PaymentRecord> paymentRecords = new ArrayList<>();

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

    public BigDecimal getRemainingAmount() {
        BigDecimal total = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        BigDecimal paid = paidAmount != null ? paidAmount : BigDecimal.ZERO;
        return total.subtract(paid).max(BigDecimal.ZERO);
    }

    public boolean isOverdue(LocalDate today) {
        return dueDate != null && today.isAfter(dueDate) && getRemainingAmount().signum() > 0;
    }

    public void registerPayment(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Kwota wpłaty musi być większa od zera");
        }
        if (amount.compareTo(getRemainingAmount()) > 0) {
            throw new IllegalArgumentException("Wpłata jest większa niż pozostała kwota: " + getRemainingAmount());
        }
        paidAmount = (paidAmount != null ? paidAmount : BigDecimal.ZERO).add(amount);
        refreshStatus();
    }

    public LocalDate getDueDate() { return dueDate; }

    public String getPaymentStatus() { return paymentStatus; }

    public List<PaymentRecord> getPaymentRecords() { return paymentRecords; }

    // zmiana ceny bazowej przelicza sumę do zapłaty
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
        refreshStatus();
    }

    private void refreshStatus() {
        BigDecimal paid = paidAmount != null ? paidAmount : BigDecimal.ZERO;
        if (paid.signum() <= 0) {
            paymentStatus = UNPAID;
        } else if (getRemainingAmount().signum() == 0) {
            paymentStatus = PAID;
        } else {
            paymentStatus = PARTIALLY_PAID;
        }
    }
}