package pl.edu.agh.to.travelagency.frontend.model;

public record AgencyRequestDto(
        String taxId,
        String name,
        String email,
        String phone,
        String address
) {}
