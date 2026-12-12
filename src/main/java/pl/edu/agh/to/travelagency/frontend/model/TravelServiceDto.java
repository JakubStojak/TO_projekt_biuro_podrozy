package pl.edu.agh.to.travelagency.frontend.model;

import java.util.UUID;

public record TravelServiceDto(
        UUID id,
        String name,
        String description,
        String category,
        String dedicatedVacationType
) {}
