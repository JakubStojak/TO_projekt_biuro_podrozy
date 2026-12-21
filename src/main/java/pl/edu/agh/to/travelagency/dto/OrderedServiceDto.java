package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceProvider;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record OrderedServiceDto(UUID itemId, UUID serviceId, String service, String category,
                                ServiceProvider provider, int quantity, LocalDate serviceDate, boolean extraPaid,
                                BigDecimal price, BigDecimal walletCovered, BigDecimal outOfPocket) {}
