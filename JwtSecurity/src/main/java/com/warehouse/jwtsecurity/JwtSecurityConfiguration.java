package com.warehouse.jwtsecurity;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtSecurityConfiguration {

    @Bean
    public AccessTokenDecoder accessTokenDecoder(final JwtProperties jwtProperties) {
        return new AccessTokenDecoder(jwtProperties);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(final AccessTokenDecoder accessTokenDecoder,
                                                           final AccessTokenPrincipalMapper accessTokenPrincipalMapper) {
        return new JwtAuthenticationFilter(accessTokenDecoder, accessTokenPrincipalMapper);
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            final JwtAuthenticationFilter jwtAuthenticationFilter) {
        final FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public StatelessJwtSecurity statelessJwtSecurity(final JwtAuthenticationFilter jwtAuthenticationFilter) {
        return new StatelessJwtSecurity(jwtAuthenticationFilter);
    }
}
