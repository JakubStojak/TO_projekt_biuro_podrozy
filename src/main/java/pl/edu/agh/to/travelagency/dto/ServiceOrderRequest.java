package pl.edu.agh.to.travelagency.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ServiceOrderRequest(UUID serviceId, int quantity, LocalDate serviceDate) {}
