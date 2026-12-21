package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceOption;
import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

public record ServiceRequest(String name, String description, String category,
                             VacationType dedicatedVacationType, ServiceProvider serviceProvider,
                             ServiceOption serviceOption) {}
