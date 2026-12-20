package pl.edu.agh.to.travelagency.frontend.model;

import java.util.UUID;

public record AgencyDto(
        UUID id,
        String taxId,
        String name,
        String email,
        String phone,
        String address
) {}
