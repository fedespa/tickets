package com.ticket.app.config.security;

import com.ticket.app.modules.user.model.UserEntity;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final UserEntity user;

    public CustomUserDetails(UserEntity user) {
        this.user = user;
    }

    public UserEntity getUser() {
        return this.user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        List<GrantedAuthority> authorities = new ArrayList<>();

        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        if (user.getOrganizerProfile() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ORGANIZER"));
        }

        return authorities;

    }

    @Override
    public @Nullable String getPassword() {
        return this.user.getPassword();
    }

    public Long getId() {
        return this.user.getId();
    }

    public String getFirstName() {
        return this.user.getFirstName();
    }
    public String getLastName() {
        return this.user.getLastName();
    }

    public String getFullName(){
        return this.getFirstName() + " " + this.getLastName();
    }

    public Long getOrganizerId() {
        return this.user.getOrganizerProfile().getId();
    }

    public boolean isVerified() {
        return this.user.isVerified();
    }

    public String getDocumentNumber() {
        return this.user.getDocumentNumber();
    }

    @Override
    public String getUsername() {
        return this.user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
