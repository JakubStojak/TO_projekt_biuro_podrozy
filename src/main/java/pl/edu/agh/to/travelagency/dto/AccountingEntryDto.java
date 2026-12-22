package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

// wiersz zestawienia należności: totalAmount = base + extraServices - walletCovered
public record AccountingEntryDto(UUID contractId, String contractNumber, String client, VacationType vacationType,
                                 BigDecimal baseAmount, BigDecimal extraServicesAmount, BigDecimal walletCoveredAmount,
                                 BigDecimal totalAmount, BigDecimal paidAmount, BigDecimal remainingAmount,
                                 LocalDate dueDate, String status, boolean overdue) {}
