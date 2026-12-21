package pl.edu.agh.to.travelagency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentRecordDto(UUID id, BigDecimal amount, LocalDate paymentDate, String note) {}
