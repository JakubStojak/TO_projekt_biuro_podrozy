package pl.edu.agh.to.travelagency.frontend.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentDto(
        UUID id,
        String contractNumber,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        LocalDate dueDate,
        String status
) {
}
