package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceAvailability;
import pl.edu.agh.to.travelagency.model.ServiceOption;
import pl.edu.agh.to.travelagency.model.ServiceProvider;

public record ServiceOptionDto(ServiceOption option, String name, String category,
                               ServiceAvailability availability, int includedDailyLimit,
                               ServiceProvider provider, boolean external) {}
