package com.tenantFlow.security.service;

import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class TenantUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public UserDetails loadUserByUsername(
            String username
    ) {

        User user = userRepository
                .findOneByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return new TenantUserDetails(user);
    }

    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public TenantUserDetails loadUserById(UUID id) {

        User user = userRepository
                .findWithRoleById(id)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return new TenantUserDetails(user);
    }
}