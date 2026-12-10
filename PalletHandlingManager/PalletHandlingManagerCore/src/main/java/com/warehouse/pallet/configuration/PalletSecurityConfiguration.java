package com.warehouse.pallet.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.warehouse.jwtsecurity.AccessTokenPrincipalMapper;
import com.warehouse.jwtsecurity.JwtSecurityConfiguration;
import com.warehouse.jwtsecurity.StatelessJwtSecurity;
import com.warehouse.pallet.infrastructure.adapter.primary.mapper.AccessTokenClaimsMapper;

@Configuration
@Import(JwtSecurityConfiguration.class)
public class PalletSecurityConfiguration {

    @Bean
    public AccessTokenPrincipalMapper accessTokenPrincipalMapper() {
        return new AccessTokenClaimsMapper();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http,
                                                   final StatelessJwtSecurity statelessJwtSecurity) {
        statelessJwtSecurity.apply(http)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/actuator/**").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
