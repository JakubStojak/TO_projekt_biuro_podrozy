package pl.edu.agh.to.travelagency.security;

import org.junit.jupiter.api.Test;
import pl.edu.agh.to.travelagency.model.ServiceProvider;

import static org.junit.jupiter.api.Assertions.*;

class CurrentUserTest {

    @Test
    void missingHeaderMeansOffice() {
        assertEquals(CurrentUser.OFFICE, CurrentUser.fromHeaders(null, null));
        assertTrue(CurrentUser.fromHeaders("", null).canEdit());
    }

    @Test
    void parsesRoleAndProviderIgnoringCase() {
        CurrentUser user = CurrentUser.fromHeaders("provider", "car_rental");
        assertEquals(UserRole.PROVIDER, user.role());
        assertEquals(ServiceProvider.CAR_RENTAL, user.provider());
        assertFalse(user.canEdit());
        assertEquals("Wypożyczalnia samochodów", user.displayName());
    }

    @Test
    void providerRoleNeedsProvider() {
        assertThrows(IllegalArgumentException.class, () -> CurrentUser.fromHeaders("PROVIDER", null));
        assertThrows(IllegalArgumentException.class, () -> CurrentUser.fromHeaders("ADMIN", null));
        assertThrows(IllegalArgumentException.class, () -> CurrentUser.fromHeaders("PROVIDER", "BANK"));
    }

    @Test
    void providerIsIgnoredForOtherRoles() {
        assertNull(CurrentUser.fromHeaders("ACCOUNTING", "AIRLINE").provider());
    }
}
