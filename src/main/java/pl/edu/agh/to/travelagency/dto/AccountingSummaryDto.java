package pl.edu.agh.to.travelagency.dto;

import java.math.BigDecimal;

public record AccountingSummaryDto(int contracts, BigDecimal totalDue, BigDecimal totalPaid, BigDecimal totalRemaining,
                                   BigDecimal walletCoveredTotal, int overdueContracts, BigDecimal overdueAmount) {}
