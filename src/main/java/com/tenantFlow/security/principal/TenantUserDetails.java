package com.tenantFlow.security.principal;

import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

public class TenantUserDetails
        implements UserDetails, CredentialsContainer {
    private final UUID id;

    private final String username;

    private  String password;
    private final LocalDateTime lastSuspendedAt;

    public LocalDateTime getLastSuspendedAt() {
        return lastSuspendedAt;
    }

    private final String role;
    private final UUID roleId;
    private final String name;
    private final String email;
    private final String avatarKey;

    private final UserStatus status;

    private final Collection<? extends GrantedAuthority>
            authorities;

    public TenantUserDetails(User user) {

        this.id = user.getId();
        this.roleId = user.getRole().getId();
        this.username = user.getUsername();
        this.name = user.getName();
        this.email = user.getEmail();
        this.avatarKey = user.getAvatarKey();
        this.password = user.getPassword();

        this.status = user.getStatus();

        this.role = user.getRole().getName();
        this.lastSuspendedAt =user.getLastSuspendedAt();
        this.authorities = user.getRole()
                .getPermissions()
                .stream()
                .map(permission ->
                        new SimpleGrantedAuthority(
                                permission.getName()
                        )
                )
                .toList();
    }

    public UUID getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority>
    getAuthorities() {

        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.SUSPENDED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE;
    }
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getAvatarKey() {
        return avatarKey;
    }
    @Override
    public void eraseCredentials() {
        this.password = null;
    }
    public UUID getRoleId() {
        return roleId;
    }
}