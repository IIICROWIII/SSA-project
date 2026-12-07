package edu.istinye.surgiflow.identity.api;

import edu.istinye.surgiflow.identity.application.AuthService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.shared.ApiAuthenticationInterceptor;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @GetMapping("/bootstrap-state")
    public BootstrapStateResponse bootstrapState() { return new BootstrapStateResponse(auth.bootstrapRequired()); }

    @PostMapping("/bootstrap")
    public ResponseEntity<UserSummaryResponse> bootstrap(@Valid @RequestBody BootstrapAdminRequest request) {
        var user = auth.bootstrap(request);
        return ResponseEntity.created(URI.create("/api/v1/auth/users/" + user.id())).body(user);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) { return auth.login(request); }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        auth.logout(bearer(authorization));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public List<UserSummaryResponse> users() { return auth.listActiveUsers(); }

    @PostMapping("/users")
    public ResponseEntity<UserSummaryResponse> createUser(@Valid @RequestBody CreateUserRequest request,
            @RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        var user = auth.createUser(request, actor);
        return ResponseEntity.created(URI.create("/api/v1/auth/users/" + user.id())).body(user);
    }

    private static String bearer(String value) {
        if (value == null || !value.regionMatches(true, 0, "Bearer ", 0, 7)) return null;
        return value.substring(7).trim();
    }
    public record BootstrapStateResponse(boolean required) { }
}
