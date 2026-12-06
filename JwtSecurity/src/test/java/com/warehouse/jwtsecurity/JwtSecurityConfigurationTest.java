package com.warehouse.jwtsecurity;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.jwtsecurity.identificator.DepartmentId;
import com.warehouse.jwtsecurity.identificator.OperatorId;
import com.warehouse.jwtsecurity.identificator.UserId;
import com.warehouse.jwtsecurity.identificator.Username;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

class JwtSecurityConfigurationTest {

    private static final KeyPair KEY_PAIR = keyPair();
    private static final String PUBLIC_KEY = Base64.getEncoder().encodeToString(KEY_PAIR.getPublic().getEncoded());

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(JwtSecurityConfiguration.class, PrincipalMapperConfiguration.class)
            .withPropertyValues("jwt.public-key=" + PUBLIC_KEY, "jwt.issuer=manager-v2", "jwt.audience=manager-v2-gui");

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAuthenticateRequestWithPrincipalFromServiceMapper() {
        this.contextRunner.run(context -> {
            final JwtAuthenticationFilter filter = context.getBean(JwtAuthenticationFilter.class);
            final MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken());
            final MockFilterChain filterChain = new MockFilterChain();

            filter.doFilter(request, new MockHttpServletResponse(), filterChain);

            assertThat(filterChain.getRequest()).isNotNull();
            assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                    .isEqualTo(new AccessTokenClaims(new UserId(5L), new OperatorId(7L), new DepartmentId(11L),
                new Username("warehouse.user")));
        });
    }

    @Test
    void shouldRejectRequestWithInvalidToken() {
        this.contextRunner.run(context -> {
            final JwtAuthenticationFilter filter = context.getBean(JwtAuthenticationFilter.class);
            final MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer invalid");
            final MockHttpServletResponse response = new MockHttpServletResponse();
            final MockFilterChain filterChain = new MockFilterChain();

            filter.doFilter(request, response, filterChain);

            assertThat(response.getStatus()).isEqualTo(401);
            assertThat(filterChain.getRequest()).isNull();
        });
    }

    @Test
    void shouldPassRequestWithoutTokenToNextFilter() {
        this.contextRunner.run(context -> {
            final JwtAuthenticationFilter filter = context.getBean(JwtAuthenticationFilter.class);
            final MockFilterChain filterChain = new MockFilterChain();

            filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), filterChain);

            assertThat(filterChain.getRequest()).isNotNull();
            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        });
    }

    @Test
    void shouldNotRegisterFilterOutsideSecurityChain() {
        this.contextRunner.run(context -> assertThat(context.getBean(FilterRegistrationBean.class).isEnabled())
                .isFalse());
    }

    private static String accessToken() {
        return Jwts.builder()
                .claim("userId", 5)
                .claim("operatorId", 7)
                .claim("departmentId", 11)
                .claim("tokenType", "access")
                .setSubject("warehouse.user")
                .setIssuer("manager-v2")
                .setAudience("manager-v2-gui")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(KEY_PAIR.getPrivate(), SignatureAlgorithm.RS256)
                .compact();
    }

    private static KeyPair keyPair() {
        try {
            final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (final NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @Configuration
    static class PrincipalMapperConfiguration {

        @Bean
        public AccessTokenPrincipalMapper accessTokenPrincipalMapper() {
            return accessTokenClaims -> accessTokenClaims;
        }
    }
}
