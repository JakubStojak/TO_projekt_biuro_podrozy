package pl.edu.agh.to.travelagency.dto;

import java.util.UUID;

public record ClientRequest(UUID personId, String email, String phone, String address) {}
