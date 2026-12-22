package pl.edu.agh.to.travelagency.dto;

import java.util.UUID;

public record AgencyDto(UUID id, String taxId, String name, String email, String phone, String address) {}
