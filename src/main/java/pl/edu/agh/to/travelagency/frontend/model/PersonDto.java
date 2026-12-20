package pl.edu.agh.to.travelagency.frontend.model;

import java.time.LocalDate;
import java.util.UUID;

public record PersonDto(
        UUID id,
        String personalId,
        String firstName,
        String lastName,
        LocalDate dateOfBirth
) {
}
