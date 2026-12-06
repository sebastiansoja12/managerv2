package com.warehouse.jwtsecurity;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;

public class AccessTokenDecoder {

    private static final String ACCESS_TOKEN_TYPE = "access";

    private final JwtParser jwtParser;

    public AccessTokenDecoder(final JwtProperties jwtProperties) {
        this.jwtParser = Jwts.parserBuilder()
                .setSigningKey(JwtPublicKeys.parse(jwtProperties.publicKey()))
                .requireIssuer(jwtProperties.issuer())
                .requireAudience(jwtProperties.audience())
                .require("tokenType", ACCESS_TOKEN_TYPE)
                .build();
    }

    public AccessTokenClaims decode(final String token) {
        final Claims claims = this.jwtParser.parseClaimsJws(token).getBody();
        return new AccessTokenClaims(
                extractRequiredLongClaim(claims, "userId"),
                extractRequiredLongClaim(claims, "operatorId", "operator_id"),
                extractRequiredLongClaim(claims, "departmentId", "department_id"),
                claims.getSubject());
    }

    private Long extractRequiredLongClaim(final Claims claims, final String... claimNames) {
        for (final String claimName : claimNames) {
            final Object value = claims.get(claimName);
            if (value instanceof Number number) {
                return number.longValue();
            }
            if (value instanceof String text && !text.isBlank()) {
                return Long.valueOf(text);
            }
        }
        throw new IllegalArgumentException("Required JWT claim is missing: " + String.join(" or ", claimNames));
    }
}
