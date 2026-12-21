package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record VacationDto(UUID id, VacationType type, String offeringName, String location,
                          LocalDate startDate, LocalDate endDate, BigDecimal passengerWalletLimit,
                          String contractNumber) {}
