package pl.edu.agh.to.travelagency.security;

import jakarta.servlet.http.HttpServletRequest;
import pl.edu.agh.to.travelagency.model.ServiceProvider;

import java.util.Objects;

public record CurrentUser(UserRole role, ServiceProvider provider) {
    public static final String ROLE_HEADER = "X-User-Role";
    public static final String PROVIDER_HEADER = "X-Provider";
    public static final String REQUEST_ATTRIBUTE = CurrentUser.class.getName();
    public static final CurrentUser OFFICE = new CurrentUser(UserRole.OFFICE, null);

    public CurrentUser {
        Objects.requireNonNull(role, "role cannot be null");
        if (role == UserRole.PROVIDER && provider == null) {
            throw new IllegalArgumentException("Dla roli PROVIDER trzeba podać nagłówek " + PROVIDER_HEADER);
        }
        if (role != UserRole.PROVIDER) {
            provider = null;
        }
    }

    public static CurrentUser fromHeaders(String roleHeader, String providerHeader) {
        if (roleHeader == null || roleHeader.isBlank()) {
            return OFFICE;
        }
        UserRole role = parse(UserRole.class, roleHeader, ROLE_HEADER);
        ServiceProvider provider = providerHeader == null || providerHeader.isBlank()
                ? null : parse(ServiceProvider.class, providerHeader, PROVIDER_HEADER);
        return new CurrentUser(role, provider);
    }

    public static CurrentUser of(HttpServletRequest request) {
        Object user = request.getAttribute(REQUEST_ATTRIBUTE);
        return user instanceof CurrentUser current ? current : OFFICE;
    }

    public boolean canEdit() {
        return role == UserRole.OFFICE;
    }

    public String displayName() {
        return provider == null ? role.getDisplayName() : provider.getDisplayName();
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, String header) {
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Nieznana wartość nagłówka " + header + ": " + value);
        }
    }
}
