package com.warehouse.auth.domain.service;

import java.security.PublicKey;

import org.springframework.stereotype.Service;

import com.warehouse.auth.domain.provider.JwtKeys;
import com.warehouse.auth.domain.provider.JwtProvider;
import com.warehouse.auth.domain.vo.DecodedApiTenant;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.exceptionhandler.exception.RestException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Service
public class JwtDecodeServiceImpl implements JwtDecodeService {

    private static final String ACCESS_TOKEN_TYPE = "access";

    private final JwtProvider jwtProvider;

    private final PublicKey verificationKey;

    public JwtDecodeServiceImpl(final JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
        this.verificationKey = JwtKeys.publicKey(jwtProvider.getPublicKey());
    }

    @Override
    public DecodedApiTenant decodeJwt(final String token) {
        try {
            final Claims claims = Jwts
                    .parserBuilder()
                    .setSigningKey(this.verificationKey)
                    .requireIssuer(jwtProvider.getIssuer())
                    .requireAudience(jwtProvider.getAudience())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            if (!ACCESS_TOKEN_TYPE.equals(claims.get("tokenType", String.class))) {
                throw new RestException(ProblemCode.INVALID_ACCESS_TOKEN, 401, "Invalid access token type");
            }

            final Long operatorId = extractLongClaim(claims, "operatorId", "operator_id");
            final UserId userId = new UserId(claims.get("userId", Long.class));
            final String username = claims.get("username", String.class);

            return new DecodedApiTenant(userId, OperatorId.of(operatorId), username);
        } catch (JwtException | IllegalArgumentException e) {
            throw new RestException(ProblemCode.INVALID_ACCESS_TOKEN, 401, "Invalid or expired JWT token");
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
