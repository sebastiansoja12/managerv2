package com.warehouse.security.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jwt")
public record JwtProperties(String publicKey, String issuer, String audience) {

    public JwtProperties {
        if (isMissing(publicKey) || isMissing(issuer) || isMissing(audience)) {
            throw new IllegalStateException(
                    "JWT configuration is incomplete: set JWT_PUBLIC_KEY, JWT_ISSUER and JWT_AUDIENCE");
        }
    }

    private static boolean isMissing(final String value) {
        return value == null || value.isBlank() || value.contains("${");
    }
}
