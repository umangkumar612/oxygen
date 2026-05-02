package com.eprs.api.auth;

import com.eprs.api.common.ApiException;
import com.eprs.api.organizations.Organization;
import com.eprs.api.organizations.OrganizationRepository;
import com.eprs.api.security.JwtService;
import com.eprs.api.users.Role;
import com.eprs.api.users.User;
import com.eprs.api.users.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
public class AuthService {
    private final UserRepository users;
    private final OrganizationRepository organizations;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager authManager;

    public AuthService(UserRepository users, OrganizationRepository organizations, PasswordEncoder encoder, JwtService jwt, AuthenticationManager authManager) {
        this.users = users;
        this.organizations = organizations;
        this.encoder = encoder;
        this.jwt = jwt;
        this.authManager = authManager;
    }

    public AuthResponse register(RegisterRequest request) {
        users.findByEmail(request.email()).ifPresent(existing -> {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        });
        Role role = parseRole(request.role());
        String organizationId = resolveOrganization(role, request.organizationId(), request.organizationName(), request.name());

        User user = new User();
        user.name = request.name();
        user.email = request.email().toLowerCase();
        user.passwordHash = encoder.encode(request.password());
        user.role = role;
        user.organizationId = organizationId;
        user.profession = StringUtils.hasText(request.profession()) ? request.profession() : null;
        User saved = users.save(user);
        return AuthResponse.of(jwt.generate(saved), saved, organizationName(saved.organizationId));
    }

    public AuthResponse login(LoginRequest request) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = users.findByEmail(request.email()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return AuthResponse.of(jwt.generate(user), user, organizationName(user.organizationId));
    }

    public List<Map<String, String>> organizationOptions() {
        return organizations.findAll().stream()
                .map(organization -> Map.of("id", organization.id, "name", organization.name))
                .toList();
    }

    private Role parseRole(String rawRole) {
        try {
            return Role.valueOf(rawRole);
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported role");
        }
    }

    private String resolveOrganization(Role role, String organizationId, String organizationName, String fallbackName) {
        if (role == Role.ADMIN) {
            return null;
        }
        if (StringUtils.hasText(organizationId)) {
            organizations.findById(organizationId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
            return organizationId;
        }
        Organization organization = new Organization();
        organization.name = StringUtils.hasText(organizationName) ? organizationName : fallbackName + " Organization";
        organization.code = organization.name.toUpperCase().replace(" ", "-");
        return organizations.save(organization).id;
    }

    private String organizationName(String organizationId) {
        if (!StringUtils.hasText(organizationId)) {
            return null;
        }
        return organizations.findById(organizationId).map(org -> org.name).orElse(null);
    }
}
