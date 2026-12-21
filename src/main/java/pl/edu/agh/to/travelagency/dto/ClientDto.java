package pl.edu.agh.to.travelagency.dto;

import java.util.UUID;

public record ClientDto(UUID id, String fullName, String email, String phone, String address) {}
