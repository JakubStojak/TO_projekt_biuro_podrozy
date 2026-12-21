package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
public class PaymentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "payment_due_id", nullable = false)
    private PaymentDue paymentDue;

    @Column(nullable = false)
    private BigDecimal amount;

    private LocalDate paymentDate;

    private String note;

    protected PaymentRecord() {}

    public PaymentRecord(PaymentDue paymentDue, BigDecimal amount, LocalDate paymentDate, String note) {
        this.paymentDue = Objects.requireNonNull(paymentDue);
        this.amount = Objects.requireNonNull(amount);
        this.paymentDate = paymentDate;
        this.note = note;
    }

    public UUID getId() { return id; }

    public PaymentDue getPaymentDue() { return paymentDue; }

    public BigDecimal getAmount() { return amount; }

    public LocalDate getPaymentDate() { return paymentDate; }

    public String getNote() { return note; }
}
