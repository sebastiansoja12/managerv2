package com.warehouse.auth.domain.provider;

import java.util.Objects;

import org.springframework.boot.context.properties.ConfigurationProperties;

import jakarta.validation.constraints.NotNull;

@ConfigurationProperties("jwt")
public class JwtProvider {

    @NotNull
    private String privateKey;

    @NotNull
    private String publicKey;

    @NotNull
    private Long expiration;

    @NotNull
    private Long refreshTokenExpiration;

    @NotNull
    private String issuer;

    @NotNull
    private String audience;

    public JwtProvider() {
    }

    public void setPrivateKey(final String privateKey) {
        this.privateKey = privateKey;
    }

    public void setPublicKey(final String publicKey) {
        this.publicKey = publicKey;
    }

    public void setExpiration(final Long expiration) {
        this.expiration = expiration;
    }

    public void setRefreshTokenExpiration(final Long refreshTokenExpiration) {
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public Long getExpiration() {
        return expiration;
    }

    public Long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }

    public String getIssuer() {
        return issuer;
    }

    public String getAudience() {
        return audience;
    }

    public void setIssuer(final String issuer) {
        this.issuer = issuer;
    }

    public void setAudience(final String audience) {
        this.audience = audience;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JwtProvider other)) {
            return false;
        }
        return Objects.equals(privateKey, other.privateKey)
                && Objects.equals(publicKey, other.publicKey)
                && Objects.equals(expiration, other.expiration)
                && Objects.equals(refreshTokenExpiration, other.refreshTokenExpiration)
                && Objects.equals(issuer, other.issuer)
                && Objects.equals(audience, other.audience);
    }

    @Override
    public int hashCode() {
        return Objects.hash(privateKey, publicKey, expiration, refreshTokenExpiration, issuer, audience);
    }

    @Override
    public String toString() {
        return "JwtProvider(expiration=" + expiration
                + ", refreshTokenExpiration=" + refreshTokenExpiration
                + ", issuer=" + issuer
                + ", audience=" + audience + ")";
    }
}
