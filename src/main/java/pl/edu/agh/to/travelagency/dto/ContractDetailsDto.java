package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ContractDetailsDto(UUID id, String contractNumber, VacationType vacationType,
                                 String offeringName, String location, LocalDate startDate, LocalDate endDate,
                                 String client, String agency, List<String> participants, String status,
                                 List<OrderedServiceDto> services,
                                 BigDecimal baseAmount, BigDecimal extraServicesAmount,
                                 BigDecimal walletLimit, BigDecimal walletUsed, BigDecimal walletRemaining,
                                 BigDecimal totalAmount, BigDecimal paidAmount, String paymentStatus) {}
