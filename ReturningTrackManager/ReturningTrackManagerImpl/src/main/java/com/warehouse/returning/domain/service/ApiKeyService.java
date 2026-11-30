package com.warehouse.returning.domain.service;

import java.security.PublicKey;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.provider.JwtProvider;
import com.warehouse.returning.domain.provider.JwtPublicKeys;
import com.warehouse.returning.domain.vo.DecodedApiOperator;
import com.warehouse.returning.domain.vo.UserId;
import com.warehouse.returning.infrastructure.adapter.secondary.exception.RestException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Service
public class ApiKeyService {

    private static final String TOKEN_TYPE_CLAIM = "tokenType";

    private static final String ACCESS_TOKEN_TYPE = "access";

    private final JwtProvider jwtProvider;

    private final PublicKey verificationKey;

    public ApiKeyService(final JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
        this.verificationKey = JwtPublicKeys.parse(jwtProvider.getPublicKey());
    }

    public DecodedApiOperator decodeJwt(final String token) {
        try {
            final Claims claims = Jwts
                    .parserBuilder()
                    .setSigningKey(this.verificationKey)
                    .requireIssuer(jwtProvider.getIssuer())
                    .requireAudience(jwtProvider.getAudience())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            if (!ACCESS_TOKEN_TYPE.equals(claims.get(TOKEN_TYPE_CLAIM, String.class))) {
                throw new RestException(401, "Invalid or expired JWT token");
            }

            final UserId userId = new UserId(claims.get("userId", Long.class));
            final DepartmentId departmentId = Optional.ofNullable(extractLongClaim(claims, "departmentId"))
                    .map(DepartmentId::new)
                    .orElseThrow(() -> new IllegalArgumentException("Department ID is required"));
            final OperatorId operatorId = Optional.ofNullable(extractLongClaim(claims, "operatorId", "operator_id"))
                    .map(OperatorId::of)
                    .orElse(null);
            final String issuer = claims.get("username", String.class);

            return new DecodedApiOperator(userId, departmentId, operatorId, issuer);
        } catch (JwtException | IllegalArgumentException e) {
            throw new RestException(401, "Invalid or expired JWT token");
        }
    }

    private Long extractLongClaim(final Claims claims, final String... claimNames) {
        for (final String claimName : claimNames) {
            final Object value = claims.get(claimName);
            if (value instanceof Number number) {
                return number.longValue();
            }
            if (value instanceof String text && !text.isBlank()) {
                return Long.valueOf(text);
            }
        }
        return null;
    }
}
