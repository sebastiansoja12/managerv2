package com.warehouse.jwtsecurity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.warehouse.jwtsecurity.identificator.DepartmentId;
import com.warehouse.jwtsecurity.identificator.OperatorId;
import com.warehouse.jwtsecurity.identificator.UserId;
import com.warehouse.jwtsecurity.identificator.Username;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

class AccessTokenDecoderTest {

    private static final KeyPair KEY_PAIR = keyPair();
    private static final String PUBLIC_KEY = Base64.getEncoder().encodeToString(KEY_PAIR.getPublic().getEncoded());
    private static final JwtProperties PROPERTIES = new JwtProperties(PUBLIC_KEY, "manager-v2", "manager-v2-gui");

    private final AccessTokenDecoder accessTokenDecoder = new AccessTokenDecoder(PROPERTIES);

    @Test
    void shouldExtractUserOperatorDepartmentAndSubject() {
        final String token = token(Map.of("userId", 5, "operatorId", 7, "departmentId", "11", "tokenType", "access"));

        final AccessTokenClaims claims = this.accessTokenDecoder.decode(token);

        assertThat(claims).isEqualTo(new AccessTokenClaims(new UserId(5L), new OperatorId(7L), new DepartmentId(11L),
                new Username("warehouse.user")));
    }

    @Test
    void shouldAcceptSnakeCaseOperatorAndDepartmentClaims() {
        final String token = token(Map.of("userId", 5, "operator_id", 7, "department_id", 11, "tokenType", "access"));

        final AccessTokenClaims claims = this.accessTokenDecoder.decode(token);

        assertThat(claims.operatorId()).isEqualTo(new OperatorId(7L));
        assertThat(claims.departmentId()).isEqualTo(new DepartmentId(11L));
    }

    @Test
    void shouldRejectTokenWithoutOperator() {
        final String token = token(Map.of("userId", 5, "departmentId", 11, "tokenType", "access"));

        assertThatThrownBy(() -> this.accessTokenDecoder.decode(token)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectRefreshToken() {
        final String token = token(Map.of("userId", 5, "operatorId", 7, "departmentId", 11, "tokenType", "refresh"));

        assertThatThrownBy(() -> this.accessTokenDecoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void shouldRejectTokenSignedWithSharedSecret() {
        final String forgedToken = Jwts.builder()
                .claim("userId", 5)
                .claim("operatorId", 7)
                .claim("departmentId", 11)
                .claim("tokenType", "access")
                .setIssuer("manager-v2")
                .setAudience("manager-v2-gui")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(KEY_PAIR.getPublic().getEncoded()), SignatureAlgorithm.HS256)
                .compact();

        assertThatThrownBy(() -> this.accessTokenDecoder.decode(forgedToken)).isInstanceOf(JwtException.class);
    }

    @Test
    void shouldFailFastWhenPublicKeyIsNotResolved() {
        assertThatThrownBy(() -> new JwtProperties("${JWT_PUBLIC_KEY}", "manager-v2", "manager-v2-gui"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_PUBLIC_KEY");
    }

    @Test
    void shouldReportInvalidPublicKeyEncoding() {
        final JwtProperties properties = new JwtProperties("not_base64_key", "manager-v2", "manager-v2-gui");

        assertThatThrownBy(() -> new AccessTokenDecoder(properties))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Base64");
    }

    private String token(final Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject("warehouse.user")
                .setIssuer("manager-v2")
                .setAudience("manager-v2-gui")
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
