package com.warehouse.pallet.infrastructure.adapter.primary;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import com.warehouse.pallet.configuration.JwtProperties;
import com.warehouse.pallet.configuration.identificator.DepartmentId;
import com.warehouse.pallet.configuration.identificator.OperatorId;
import com.warehouse.pallet.domain.vo.UserContext;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtDecodeServiceTest {

    private static final KeyPair KEY_PAIR = keyPair();
    private static final String PUBLIC_KEY = Base64.getEncoder().encodeToString(KEY_PAIR.getPublic().getEncoded());
    private static final JwtProperties PROPERTIES = new JwtProperties(PUBLIC_KEY, "manager-v2", "manager-v2-gui");

    private final JwtDecodeService jwtDecodeService = new JwtDecodeService(PROPERTIES);

    @Test
    void shouldExtractUserOperatorAndDepartment() {
        final UserContext userContext = this.jwtDecodeService.decode(token(Map.of(
                "userId", 5, "operatorId", 7, "departmentId", "11", "tokenType", "access")));

        assertThat(userContext.userId().value()).isEqualTo(5L);
        assertThat(userContext.operatorId()).isEqualTo(new OperatorId(7L));
        assertThat(userContext.departmentId()).isEqualTo(new DepartmentId(11L));
    }

    @Test
    void shouldRejectTokenWithoutOperator() {
        final String token = token(Map.of("userId", 5, "departmentId", 11, "tokenType", "access"));

        assertThatThrownBy(() -> this.jwtDecodeService.decode(token)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectRefreshToken() {
        final String token = token(Map.of("userId", 5, "operatorId", 7, "departmentId", 11, "tokenType", "refresh"));

        assertThatThrownBy(() -> this.jwtDecodeService.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void shouldFailFastWhenPublicKeyIsNotResolved() {
        assertThatThrownBy(() -> new JwtProperties("${JWT_PUBLIC_KEY}", "manager-v2", "manager-v2-gui"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_PUBLIC_KEY");
    }

    @Test
    void shouldReportInvalidPublicKeyEncoding() {
        assertThatThrownBy(() -> new JwtDecodeService(new JwtProperties("not_base64_key", "manager-v2", "manager-v2-gui")))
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

        assertThatThrownBy(() -> this.jwtDecodeService.decode(forgedToken)).isInstanceOf(JwtException.class);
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
