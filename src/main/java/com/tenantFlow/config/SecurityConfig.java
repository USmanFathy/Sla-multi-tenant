package com.tenantFlow.config;

import com.tenantFlow.security.jwt.TenantJwtAuthenticationConverter;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tenantFlow.security.service.TenantUserDetailsService;
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public DaoAuthenticationProvider tenantAuthenticationProvider(
            TenantUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean("tenantAuthenticationManager")
    public AuthenticationManager tenantAuthenticationManager(
            DaoAuthenticationProvider tenantAuthenticationProvider
    ) {

        return new ProviderManager(
                tenantAuthenticationProvider
        );
    }
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            TenantJwtAuthenticationConverter jwtConverter
    ) throws Exception {

        return http

                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                "/api/auth/tenant/resolve",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/reset-password",
                                "/api/auth/forgot-password",
                                "/api/auth/logout",
                                "/api/auth/forgot-password",
                                "/api/auth/register",
                                "/api/auth/verify-email",
                                "/uploads/registration-avatars/**",
                                "/uploads/user-avatars/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt
                                .decoder(jwtDecoder)
                                .jwtAuthenticationConverter(
                                        jwtConverter
                                )
                        )
                )

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                new BearerTokenAuthenticationEntryPoint()
                        )
                )

                .build();
    }
}