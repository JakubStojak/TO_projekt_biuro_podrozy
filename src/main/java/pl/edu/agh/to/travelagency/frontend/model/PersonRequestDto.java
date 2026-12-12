package pl.edu.agh.to.travelagency.frontend.model;

import java.time.LocalDate;

public record PersonRequestDto(
        String personalId,
        String firstName,
        String lastName,
        LocalDate dateOfBirth
) {}
