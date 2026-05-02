package com.eprs.api.security;

import com.eprs.api.users.Role;
import com.eprs.api.users.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AppUserDetails implements UserDetails {
    private final User user;

    public AppUserDetails(User user) {
        this.user = user;
    }

    public User user() {
        return user;
    }

    public String organizationId() {
        return user.organizationId;
    }

    public Role role() {
        return user.role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.role.name()));
    }

    @Override
    public String getPassword() {
        return user.passwordHash;
    }

    @Override
    public String getUsername() {
        return user.email;
    }
}
