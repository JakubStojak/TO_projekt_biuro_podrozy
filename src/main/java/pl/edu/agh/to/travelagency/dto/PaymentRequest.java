package pl.edu.agh.to.travelagency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// wpłata księgowości; paymentDate null = dzisiaj
public record PaymentRequest(BigDecimal amount, LocalDate paymentDate, String note) {}
