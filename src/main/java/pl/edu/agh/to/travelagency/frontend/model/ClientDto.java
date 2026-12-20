package pl.edu.agh.to.travelagency.frontend.model;

import java.util.UUID;

public record ClientDto (
        UUID id,
        String fullName,
        String email,
        String phone,
        String address
) {
}
