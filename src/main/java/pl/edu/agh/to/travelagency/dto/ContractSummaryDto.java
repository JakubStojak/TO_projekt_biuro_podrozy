package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ContractSummaryDto(UUID id, String contractNumber, VacationType vacationType,
                                 String offeringName, String location, LocalDate startDate, LocalDate endDate,
                                 UUID clientId, String client, String agency, List<String> participants,
                                 LocalDate signingDate, String status,
                                 BigDecimal totalAmount, BigDecimal paidAmount, String paymentStatus) {}
