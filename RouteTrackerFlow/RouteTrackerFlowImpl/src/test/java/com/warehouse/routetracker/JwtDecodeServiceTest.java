package com.warehouse.routetracker;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;

import org.junit.jupiter.api.Test;

import com.warehouse.routetracker.configuration.JwtProperties;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.OperatorId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.domain.vo.UserContext;
import com.warehouse.routetracker.infrastructure.adapter.primary.JwtDecodeService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

class JwtDecodeServiceTest {

    private static final KeyPair KEY_PAIR = keyPair();
    private static final String PUBLIC_KEY = Base64.getEncoder().encodeToString(KEY_PAIR.getPublic().getEncoded());
    private static final String ISSUER = "manager-v2";
    private static final String AUDIENCE = "manager-v2-gui";

    @Test
    void shouldDecodeUserOperatorAndDepartmentFromAccessToken() {
        final JwtDecodeService jwtDecodeService = new JwtDecodeService(
                new JwtProperties(PUBLIC_KEY, ISSUER, AUDIENCE)
        );
        final String token = createAccessToken(42L, 7L, 10L);

        final UserContext userContext = jwtDecodeService.decode(token);

        assertThat(userContext.userId()).isEqualTo(new UserId(42L));
        assertThat(userContext.operatorId()).isEqualTo(new OperatorId(7L));
        assertThat(userContext.departmentId()).isEqualTo(new DepartmentId(10L));
    }

    private String createAccessToken(final Long userId, final Long operatorId, final Long departmentId) {
        return Jwts.builder()
                .setSubject("user")
                .setIssuer(ISSUER)
                .setAudience(AUDIENCE)
                .claim("tokenType", "access")
                .claim("userId", userId)
                .claim("operatorId", operatorId)
                .claim("departmentId", departmentId)
                .setIssuedAt(new Date())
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

}
