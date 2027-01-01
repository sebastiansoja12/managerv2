package com.warehouse.auth.configuration;

import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.TenantAccessPolicy;
import com.warehouse.commonassets.exception.ProblemCode;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.warehouse.auth.application.port.primary.UserPort;

@Configuration
public class ExternalSecurityConfiguration {

    @Bean
    @Order(2)
    public SecurityFilterChain externalSecurityFilterChain(final HttpSecurity http,
                                                           final UserPort userPort,
                                                           final TenantAccessPolicy tenantAccessPolicy,
                                                           final ApiKeyEncoder apiKeyEncoder,
                                                           final ApiExposureProperties apiExposureProperties)
            throws Exception {
        final ExternalApiProblemWriter problemWriter = new ExternalApiProblemWriter();
        final ExternalApiKeyAuthenticationFilter externalApiKeyAuthenticationFilter =
                new ExternalApiKeyAuthenticationFilter(userPort, tenantAccessPolicy, apiKeyEncoder,
                        apiExposureProperties, problemWriter);

        http
                .securityMatcher(apiExposureProperties.externalSecurityMatchers())
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authenticationException) -> {
                            response.setHeader(HttpHeaders.WWW_AUTHENTICATE,
                                    ExternalApiKeyAuthenticationFilter.BEARER_REALM);
                            problemWriter.write(request, response, ProblemCode.UNAUTHORIZED,
                                    HttpServletResponse.SC_UNAUTHORIZED, "Valid API key is required");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                problemWriter.write(request, response, ProblemCode.ACCESS_DENIED,
                                        HttpServletResponse.SC_FORBIDDEN, "Access denied")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().hasAuthority(ExternalApiKeyAuthenticationFilter.EXTERNAL_AUTHORITY))
                .addFilterBefore(externalApiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
