package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VacationRequest(VacationType type, String offeringName, String location,
                              LocalDate startDate, LocalDate endDate, BigDecimal passengerWalletLimit) {}
