package edu.istinye.surgiflow.shared;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.identity.application.AuthService;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.identity.domain.UserRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiAuthenticationInterceptor implements HandlerInterceptor {
    public static final String USER_ATTRIBUTE = "surgiflow.authenticatedUser";
    private static final Set<UserRole> AUTHENTICATED_ROLES = Set.of(UserRole.values());
    private final AuthService auth;
    private final AuditLogService audit;
    public ApiAuthenticationInterceptor(AuthService auth, AuditLogService audit) { this.auth = auth; this.audit = audit; }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !request.getRequestURI().startsWith("/api/v1/")) return true;
        String path = request.getRequestURI();
        String method = request.getMethod().toUpperCase(java.util.Locale.ROOT);
        if (isPublic(path, method)) return true;

        ApplicationUser user = auth.resolve(bearer(request.getHeader("Authorization"))).orElse(null);
        if (user == null) {
            writeError(response, 401, "UNAUTHENTICATED", "A valid Bearer session is required.");
            return false;
        }
        request.setAttribute(USER_ATTRIBUTE, user);
        Set<UserRole> allowed = requiredRoles(path, method);
        if (allowed != null && !allowed.contains(user.role())) {
            audit.recordDenied(user, path, "role " + user.role() + " is not permitted");
            writeError(response, 403, "FORBIDDEN", "Your account role is not permitted to perform this operation.");
            return false;
        }
        return true;
    }

    private static boolean isPublic(String path, String method) {
        return (path.equals("/api/v1/auth/bootstrap-state") && method.equals("GET"))
                || (path.equals("/api/v1/auth/bootstrap") && method.equals("POST"))
                || (path.equals("/api/v1/auth/login") && method.equals("POST"));
    }

    private static Set<UserRole> requiredRoles(String path, String method) {
        if (path.equals("/api/v1/auth/users")) return Set.of(UserRole.ADMIN);
        if (path.equals("/api/v1/auth/logout") || path.equals("/api/v1/auth/password")) return Set.of(UserRole.SCHEDULER, UserRole.SURGEON, UserRole.ANESTHESIA, UserRole.NURSE, UserRole.ADMIN);
        if (path.equals("/api/v1/audit")) return Set.of(UserRole.SCHEDULER, UserRole.ADMIN);
        if (path.equals("/api/v1/resources") && method.equals("GET")) return Set.of(UserRole.SCHEDULER, UserRole.ADMIN);
        if ((path.equals("/api/v1/ui/resources") || path.equals("/api/v1/assignments")
                || path.equals("/api/v1/ui/cases") || path.matches("/api/v1/ui/cases/[^/]+"))
                && method.equals("GET")) return AUTHENTICATED_ROLES;
        if ((path.equals("/api/v1/operating-rooms") || path.matches("/api/v1/operating-rooms/[^/]+")
                || path.equals("/api/v1/staff-members") || path.equals("/api/v1/equipment-items"))
                && method.equals("GET")) return Set.of(UserRole.SCHEDULER, UserRole.ADMIN);
        if (path.matches("/api/v1/operating-rooms/[^/]+/unavailability")
                && (method.equals("GET") || method.equals("POST"))) return Set.of(UserRole.SCHEDULER, UserRole.ADMIN);
        if (path.equals("/api/v1/schedule-assignments") || path.matches("/api/v1/cases/[^/]+/schedule-candidates")) return Set.of(UserRole.SCHEDULER);
        if (path.matches("/api/v1/cases/[^/]+/cancel") || path.matches("/api/v1/ui/cases/[^/]+/cancel")) return Set.of(UserRole.SCHEDULER, UserRole.SURGEON);
        if (path.equals("/api/v1/ui/cases") && method.equals("POST")) return Set.of(UserRole.SCHEDULER, UserRole.SURGEON);
        // The legacy domain API has no actor-aware case filtering, so keep it to trusted roles.
        if ((path.equals("/api/v1/cases") && method.equals("POST"))
                || (path.matches("/api/v1/cases/[^/]+") && method.equals("GET"))) {
            return Set.of(UserRole.SCHEDULER, UserRole.ADMIN);
        }
        if (method.equals("POST") && (path.startsWith("/api/v1/operating-rooms")
                || path.startsWith("/api/v1/staff-members") || path.startsWith("/api/v1/equipment-items"))) return Set.of(UserRole.ADMIN);
        // Fail closed: new API routes need an explicit access rule before they are exposed.
        return Set.of();
    }

    private static String bearer(String value) {
        if (value == null || !value.regionMatches(true, 0, "Bearer ", 0, 7)) return null;
        return value.substring(7).trim();
    }

    private static void writeError(HttpServletResponse response, int status, String code, String detail) throws IOException {
        response.setStatus(status); response.setContentType("application/problem+json"); response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"" + code + "\",\"status\":" + status
                + ",\"detail\":\"" + detail + "\",\"code\":\"" + code + "\"}");
    }
}
