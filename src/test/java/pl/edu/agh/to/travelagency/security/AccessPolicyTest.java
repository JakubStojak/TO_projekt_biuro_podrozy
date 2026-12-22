package pl.edu.agh.to.travelagency.security;

import org.junit.jupiter.api.Test;
import pl.edu.agh.to.travelagency.model.ServiceProvider;

import static org.junit.jupiter.api.Assertions.*;

class AccessPolicyTest {

    private final AccessPolicy policy = new AccessPolicy();
    private final CurrentUser accounting = new CurrentUser(UserRole.ACCOUNTING, null);
    private final CurrentUser airline = new CurrentUser(UserRole.PROVIDER, ServiceProvider.AIRLINE);

    @Test
    void officeCanDoEverything() {
        assertTrue(policy.isAllowed(CurrentUser.OFFICE, "GET", "/api/contracts"));
        assertTrue(policy.isAllowed(CurrentUser.OFFICE, "PUT", "/api/contracts/1"));
        assertTrue(policy.isAllowed(CurrentUser.OFFICE, "DELETE", "/api/agencies/1"));
        assertTrue(policy.isAllowed(CurrentUser.OFFICE, "POST", "/api/csv/import"));
    }

    @Test
    void accountingReadsEverythingButEditsOnlyAccounting() {
        assertTrue(policy.isAllowed(accounting, "GET", "/api/contracts"));
        assertTrue(policy.isAllowed(accounting, "GET", "/api/contracts/1"));
        assertTrue(policy.isAllowed(accounting, "POST", "/api/accounting/contracts/1/payments"));
        assertFalse(policy.isAllowed(accounting, "PUT", "/api/contracts/1"));
        assertFalse(policy.isAllowed(accounting, "POST", "/api/contracts/1/services"));
        assertFalse(policy.isAllowed(accounting, "POST", "/api/csv/export"));
    }

    @Test
    void providerSeesOnlyOwnOrders() {
        assertTrue(policy.isAllowed(airline, "GET", "/api/providers/AIRLINE/orders"));
        assertFalse(policy.isAllowed(airline, "GET", "/api/providers/INSURER/orders"));
        assertFalse(policy.isAllowed(airline, "GET", "/api/contracts"));
        assertFalse(policy.isAllowed(airline, "GET", "/api/payments"));
        assertFalse(policy.isAllowed(airline, "POST", "/api/providers/AIRLINE/orders"));
    }

    @Test
    void everyoneCanCheckSession() {
        assertTrue(policy.isAllowed(airline, "GET", "/api/session"));
        assertTrue(policy.isAllowed(accounting, "GET", "/api/session/users"));
    }
}
