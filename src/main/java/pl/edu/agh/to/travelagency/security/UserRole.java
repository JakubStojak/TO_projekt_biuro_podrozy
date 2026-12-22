package pl.edu.agh.to.travelagency.security;

public enum UserRole {
    OFFICE("Biuro"),
    ACCOUNTING("Księgowość"),
    PROVIDER("Dostawca usług");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
