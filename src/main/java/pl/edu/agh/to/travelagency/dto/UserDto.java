package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.security.UserRole;

// użytkownik do przełącznika we froncie; role i provider wysyłamy potem w nagłówkach X-User-Role i X-Provider
public record UserDto(UserRole role, ServiceProvider provider, String displayName, boolean canEdit) {}
