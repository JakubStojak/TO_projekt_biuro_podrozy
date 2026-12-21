package pl.edu.agh.to.travelagency.model;

public enum ServiceProvider {
    AIRLINE("Linie lotnicze"),
    HOTEL("Hotel"),
    SHIP("Statek"),
    RESTAURANT("Restauracja"),
    SPA("SPA"),
    LOCAL_TOUR_COMPANY("Lokalna firma wycieczkowa"),
    INSURER("Ubezpieczyciel"),
    CAR_RENTAL("Wypożyczalnia samochodów");

    private final String displayName;

    ServiceProvider(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isExternal() {
        return this == AIRLINE || this == INSURER || this == CAR_RENTAL || this == LOCAL_TOUR_COMPANY;
    }
}
