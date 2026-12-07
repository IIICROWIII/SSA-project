package edu.istinye.surgiflow.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.identity.application.AuthService;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.identity.domain.UserRole;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ApiAuthenticationInterceptorTest {
    private AuthService auth;
    private AuditLogService audit;
    private ApiAuthenticationInterceptor interceptor;

    @BeforeEach
    void setUp() {
        auth = mock(AuthService.class);
        audit = mock(AuditLogService.class);
        interceptor = new ApiAuthenticationInterceptor(auth, audit);
    }

    @Test
    void rejectsProtectedRequestWithoutSession() throws Exception {
        MockHttpServletRequest request = request("GET", "/api/v1/auth/users", null);
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(auth.resolve(null)).thenReturn(Optional.empty());

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertEquals(false, allowed);
        assertEquals(401, response.getStatus());
    }

    @Test
    void blocksSurgeonFromAdminOnlyUserManagement() throws Exception {
        ApplicationUser surgeon = user(UserRole.SURGEON);
        MockHttpServletRequest request = request("POST", "/api/v1/auth/users", surgeon);
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(auth.resolve("session-token")).thenReturn(Optional.of(surgeon));

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertEquals(false, allowed);
        assertEquals(403, response.getStatus());
        verify(audit).recordDenied(surgeon, "/api/v1/auth/users", "role SURGEON is not permitted");
    }

    @Test
    void allowsSchedulerToGenerateCandidatesAndReadResources() throws Exception {
        ApplicationUser scheduler = user(UserRole.SCHEDULER);

        assertAllowed("GET", "/api/v1/cases/00000000-0000-0000-0000-000000000001/schedule-candidates", scheduler);
        assertAllowed("GET", "/api/v1/staff-members", scheduler);
        assertAllowed("GET", "/api/v1/operating-rooms/00000000-0000-0000-0000-000000000002", scheduler);
        assertAllowed("POST", "/api/v1/operating-rooms/00000000-0000-0000-0000-000000000002/unavailability", scheduler);
    }

    @Test
    void limitsCreatingClinicalResourcesToAdmins() throws Exception {
        assertAllowed("POST", "/api/v1/staff-members", user(UserRole.ADMIN));
        assertForbidden("POST", "/api/v1/staff-members", user(UserRole.SCHEDULER));
        assertForbidden("POST", "/api/v1/equipment-items", user(UserRole.NURSE));
    }

    @Test
    void blocksClinicalUsersFromResourceManagementCollections() throws Exception {
        ApplicationUser nurse = user(UserRole.NURSE);
        assertForbidden("GET", "/api/v1/resources", nurse);
        assertForbidden("GET", "/api/v1/staff-members", nurse);
        assertForbidden("GET", "/api/v1/equipment-items", nurse);
        assertForbidden("GET", "/api/v1/operating-rooms", nurse);
        assertForbidden("GET", "/api/v1/operating-rooms/00000000-0000-0000-0000-000000000002/unavailability", nurse);
        assertForbidden("POST", "/api/v1/operating-rooms/00000000-0000-0000-0000-000000000002/unavailability", nurse);
    }

    @Test
    void keepsAuthenticatedOperationalSummaryAvailableToCaseAndBoardScreens() throws Exception {
        ApplicationUser surgeon = user(UserRole.SURGEON);
        assertAllowed("GET", "/api/v1/ui/resources", surgeon);
        assertAllowed("GET", "/api/v1/ui/cases", surgeon);
        assertAllowed("GET", "/api/v1/assignments", surgeon);
    }

    @Test
    void deniesUnknownApiRoutesUntilTheyReceiveAnExplicitRoleRule() throws Exception {
        assertForbidden("GET", "/api/v1/new-feature", user(UserRole.SCHEDULER));
    }

    private void assertAllowed(String method, String path, ApplicationUser user) throws Exception {
        MockHttpServletRequest request = request(method, path, user);
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(auth.resolve("session-token")).thenReturn(Optional.of(user));
        assertEquals(true, interceptor.preHandle(request, response, new Object()), method + " " + path);
        assertEquals(200, response.getStatus());
    }

    private void assertForbidden(String method, String path, ApplicationUser user) throws Exception {
        MockHttpServletRequest request = request(method, path, user);
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(auth.resolve("session-token")).thenReturn(Optional.of(user));
        assertEquals(false, interceptor.preHandle(request, response, new Object()), method + " " + path);
        assertEquals(403, response.getStatus());
    }

    private static MockHttpServletRequest request(String method, String path, ApplicationUser user) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        if (user != null) request.addHeader("Authorization", "Bearer session-token");
        return request;
    }

    private static ApplicationUser user(UserRole role) {
        return new ApplicationUser(UUID.randomUUID(), "Test User", "test@example.com", "hash", role,
                null, true, Instant.parse("2026-01-01T00:00:00Z"));
    }
}
