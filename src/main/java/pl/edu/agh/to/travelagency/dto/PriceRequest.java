package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceAvailability;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PriceRequest(UUID agencyId, UUID serviceId, VacationType vacationType, BigDecimal unitPrice,
                           LocalDate validFrom, LocalDate validTo,
                           ServiceAvailability availability, Integer includedDailyLimit) {}
