package com.warehouse.auth.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.TestJwtKeys;
import com.warehouse.auth.domain.provider.JwtKeys;
import com.warehouse.auth.domain.provider.JwtProvider;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

class JwtServiceServiceTokenTest {

    private final JwtProvider jwtProvider = mock(JwtProvider.class);

    @Test
    void shouldIssueShortLivedReturnRequestTokenForOperator() {
        doReturn(TestJwtKeys.privateKey()).when(jwtProvider).getPrivateKey();
        doReturn(TestJwtKeys.publicKey()).when(jwtProvider).getPublicKey();
        doReturn("manager-v2").when(jwtProvider).getIssuer();
        doReturn("manager-v2-gui").when(jwtProvider).getAudience();
        final JwtService jwtService = new JwtServiceImpl(jwtProvider);

        final String token = jwtService.generateServiceToken(new OperatorId(7L), new DepartmentId(3L),
                "public-return-request", 60_000L);

        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(JwtKeys.publicKey(TestJwtKeys.publicKey()))
                .build()
                .parseClaimsJws(token)
                .getBody();
        assertThat(claims.get("tokenType", String.class)).isEqualTo("access");
        assertThat(claims.get("operatorId", Long.class)).isEqualTo(7L);
        assertThat(claims.get("departmentId", Long.class)).isEqualTo(3L);
        assertThat(claims.get("userId", Long.class)).isZero();
        assertThat(claims.get("username", String.class)).isEqualTo("public-return-request");
        assertThat(claims.getSubject()).isEqualTo("public-return-request");
        assertThat(claims.getIssuer()).isEqualTo("manager-v2");
        assertThat(claims.getExpiration().getTime() - claims.getIssuedAt().getTime()).isLessThanOrEqualTo(60_000L);
    }
}
