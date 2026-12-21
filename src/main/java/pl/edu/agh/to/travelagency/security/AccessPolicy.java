package pl.edu.agh.to.travelagency.security;

import org.springframework.stereotype.Component;

@Component
public class AccessPolicy {
    private static final String API = "/api/";

    public boolean isAllowed(CurrentUser user, String method, String path) {
        String p = normalize(path);
        if (p.startsWith(API + "session/")) {
            return true;
        }
        boolean read = "GET".equalsIgnoreCase(method);
        return switch (user.role()) {
            case OFFICE -> true;
            case ACCOUNTING -> read || p.startsWith(API + "accounting/");
            case PROVIDER -> read && p.startsWith(API + "providers/" + user.provider() + "/");
        };
    }

    public String denialMessage(CurrentUser user) {
        return switch (user.role()) {
            case OFFICE -> "Brak dostępu";
            case ACCOUNTING -> "Księgowość może tylko przeglądać dane i rejestrować wpłaty";
            case PROVIDER -> "Dostawca widzi tylko listę swoich zamówień";
        };
    }

    private static String normalize(String path) {
        if (path == null) {
            return "";
        }
        int api = path.indexOf(API);
        String p = api >= 0 ? path.substring(api) : path;
        return p.endsWith("/") ? p : p + "/";
    }
}
