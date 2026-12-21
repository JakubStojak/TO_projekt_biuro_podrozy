package pl.edu.agh.to.travelagency.controller;

import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.travelagency.dto.AccountingEntryDto;
import pl.edu.agh.to.travelagency.dto.AccountingSummaryDto;
import pl.edu.agh.to.travelagency.dto.PaymentRecordDto;
import pl.edu.agh.to.travelagency.dto.PaymentRequest;
import pl.edu.agh.to.travelagency.service.AccountingService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/accounting")
public class AccountingController {
    private final AccountingService accountingService;

    public AccountingController(AccountingService accountingService) {
        this.accountingService = accountingService;
    }

    // tabela należności dla księgowości (overdue = po terminie i nie zapłacone)
    @GetMapping("payments")
    public List<AccountingEntryDto> getEntries() {
        return accountingService.getEntries();
    }

    @GetMapping("summary")
    public AccountingSummaryDto getSummary() {
        return accountingService.getSummary();
    }

    @GetMapping("contracts/{contractId}/payments")
    public List<PaymentRecordDto> getHistory(@PathVariable UUID contractId) {
        return accountingService.getHistory(contractId);
    }

    // body: {"amount": 1000, "paymentDate": "2027-01-15", "note": "przelew"}; status zmienia się sam
    @PostMapping("contracts/{contractId}/payments")
    public AccountingEntryDto registerPayment(@PathVariable UUID contractId, @RequestBody PaymentRequest req) {
        return accountingService.registerPayment(contractId, req);
    }
}
