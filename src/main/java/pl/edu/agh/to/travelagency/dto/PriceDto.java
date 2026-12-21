package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.util.UUID;

public record PriceDto(UUID id, String agency, String service, VacationType type, BigDecimal price, boolean includedInPackage) {}
