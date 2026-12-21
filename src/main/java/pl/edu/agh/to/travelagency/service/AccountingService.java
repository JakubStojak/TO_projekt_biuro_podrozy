package pl.edu.agh.to.travelagency.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.travelagency.dto.AccountingEntryDto;
import pl.edu.agh.to.travelagency.dto.AccountingSummaryDto;
import pl.edu.agh.to.travelagency.dto.PaymentRecordDto;
import pl.edu.agh.to.travelagency.dto.PaymentRequest;
import pl.edu.agh.to.travelagency.model.Contract;
import pl.edu.agh.to.travelagency.model.PaymentDue;
import pl.edu.agh.to.travelagency.model.PaymentRecord;
import pl.edu.agh.to.travelagency.repository.PaymentDueRepository;
import pl.edu.agh.to.travelagency.repository.PaymentRecordRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class AccountingService {
    private final PaymentDueRepository paymentRepo;
    private final PaymentRecordRepository recordRepo;
    private final Clock clock;

    @Autowired
    public AccountingService(PaymentDueRepository paymentRepo, PaymentRecordRepository recordRepo) {
        this(paymentRepo, recordRepo, Clock.systemDefaultZone());
    }

    AccountingService(PaymentDueRepository paymentRepo, PaymentRecordRepository recordRepo, Clock clock) {
        this.paymentRepo = paymentRepo;
        this.recordRepo = recordRepo;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<AccountingEntryDto> getEntries() {
        LocalDate today = LocalDate.now(clock);
        return paymentRepo.findAll().stream()
                .map(p -> toEntry(p, today))
                .sorted(Comparator.comparing(AccountingEntryDto::dueDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountingSummaryDto getSummary() {
        List<AccountingEntryDto> entries = getEntries();
        List<AccountingEntryDto> overdue = entries.stream().filter(AccountingEntryDto::overdue).toList();
        return new AccountingSummaryDto(
                entries.size(),
                sum(entries.stream().map(AccountingEntryDto::totalAmount).toList()),
                sum(entries.stream().map(AccountingEntryDto::paidAmount).toList()),
                sum(entries.stream().map(AccountingEntryDto::remainingAmount).toList()),
                sum(entries.stream().map(AccountingEntryDto::walletCoveredAmount).toList()),
                overdue.size(),
                sum(overdue.stream().map(AccountingEntryDto::remainingAmount).toList())
        );
    }

    @Transactional
    public AccountingEntryDto registerPayment(UUID contractId, PaymentRequest req) {
        PaymentDue payment = findByContract(contractId);
        payment.registerPayment(req.amount());
        LocalDate date = req.paymentDate() != null ? req.paymentDate() : LocalDate.now(clock);
        recordRepo.save(new PaymentRecord(payment, req.amount(), date, req.note()));
        return toEntry(paymentRepo.save(payment), LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public List<PaymentRecordDto> getHistory(UUID contractId) {
        PaymentDue payment = findByContract(contractId);
        return recordRepo.findByPaymentDueId(payment.getId()).stream()
                .sorted(Comparator.comparing(PaymentRecord::getPaymentDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(r -> new PaymentRecordDto(r.getId(), r.getAmount(), r.getPaymentDate(), r.getNote()))
                .toList();
    }

    private PaymentDue findByContract(UUID contractId) {
        return paymentRepo.findByContractId(contractId)
                .orElseThrow(() -> new NoSuchElementException("Brak należności dla umowy: " + contractId));
    }

    private static AccountingEntryDto toEntry(PaymentDue p, LocalDate today) {
        Contract c = p.getContract();
        return new AccountingEntryDto(
                c.getId(), c.getContractNumber(), c.getClient().getPerson().getFullName(),
                c.getVacation().getVacationType(),
                p.getBaseAmount(), p.getExtraServicesAmount(), p.getWalletCoveredAmount(),
                orZero(p.getTotalAmount()), orZero(p.getPaidAmount()), p.getRemainingAmount(),
                p.getDueDate(), p.getPaymentStatus(), p.isOverdue(today)
        );
    }

    private static BigDecimal sum(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
