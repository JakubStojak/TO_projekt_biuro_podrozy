package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceAvailability;
import pl.edu.agh.to.travelagency.model.ServiceProvider;

import java.math.BigDecimal;
import java.util.UUID;

public record AvailableServiceDto(UUID priceItemId, UUID serviceId, String name, String category,
                                  ServiceAvailability availability, int includedDailyLimit, BigDecimal unitPrice,
                                  ServiceProvider provider, boolean external) {}
