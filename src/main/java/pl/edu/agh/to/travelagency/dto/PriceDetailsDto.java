package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceAvailability;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PriceDetailsDto(UUID id, UUID agencyId, String agency, UUID serviceId, String service,
                              VacationType vacationType, ServiceAvailability availability, int includedDailyLimit,
                              BigDecimal unitPrice, boolean includedInPackage,
                              LocalDate validFrom, LocalDate validTo) {}
