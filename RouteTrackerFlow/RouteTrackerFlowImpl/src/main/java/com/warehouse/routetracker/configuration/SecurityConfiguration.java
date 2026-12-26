package com.warehouse.routetracker.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.warehouse.jwtsecurity.AccessTokenPrincipalMapper;
import com.warehouse.jwtsecurity.JwtSecurityConfiguration;
import com.warehouse.jwtsecurity.StatelessJwtSecurity;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.infrastructure.adapter.primary.mapper.AccessTokenClaimsMapper;
import com.warehouse.routetracker.infrastructure.adapter.secondary.CurrentUserServiceAdapter;

@Configuration
@Import(JwtSecurityConfiguration.class)
public class SecurityConfiguration {

    @Bean
    public AccessTokenPrincipalMapper accessTokenPrincipalMapper() {
        return new AccessTokenClaimsMapper();
    }

    @Bean
    public CurrentUserServicePort currentUserServicePort() {
        return new CurrentUserServiceAdapter();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http,
                                                   final StatelessJwtSecurity statelessJwtSecurity) {
        statelessJwtSecurity.apply(http)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(
                                "/actuator/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
