package pl.edu.agh.to.travelagency.dto;

import java.time.LocalDate;

public record PersonRequest(String personalId, String firstName, String lastName, LocalDate dateOfBirth) {}
