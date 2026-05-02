package com.eprs.api.auth;

import com.eprs.api.users.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/organizations")
    public List<Map<String, String>> organizations() {
        return authService.organizationOptions();
    }
}

record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password
) {}

record RegisterRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @Size(min = 8) String password,
        @NotBlank String role,
        String organizationId,
        String organizationName,
        String profession
) {}

record AuthResponse(String token, Map<String, Object> user) {
    static AuthResponse of(String token, User user, String organizationName) {
        return new AuthResponse(token, Map.of(
                "id", user.id,
                "name", user.name,
                "email", user.email,
                "role", user.role.name(),
                "organizationId", user.organizationId == null ? "" : user.organizationId,
                "organizationName", organizationName == null ? "" : organizationName,
                "profession", user.profession == null ? "" : user.profession
        ));
    }
}
