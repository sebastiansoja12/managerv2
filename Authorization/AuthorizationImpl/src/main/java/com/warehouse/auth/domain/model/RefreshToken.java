package com.warehouse.auth.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class RefreshToken {
    private String token;
    private LocalDateTime createdDate;
    private LocalDateTime expiryDate;
    private String username;
    private boolean expired;
    private boolean revoked;

    RefreshToken(final String token,
                 final LocalDateTime createdDate,
                 final LocalDateTime expiryDate,
                 final String username,
                 final boolean expired,
                 final boolean revoked) {
        this.token = token;
        this.createdDate = createdDate;
        this.expiryDate = expiryDate;
        this.username = username;
        this.expired = expired;
        this.revoked = revoked;
    }

    public boolean isActual() {
        return !isExpired() && !isRevoked();
    }

    public static RefreshTokenBuilder builder() {
        return new RefreshTokenBuilder();
    }

    public String getToken() {
        return token;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public String getUsername() {
        return username;
    }

    public boolean isExpired() {
        return expired;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    public void setCreatedDate(final LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public void setExpiryDate(final LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setExpired(final boolean expired) {
        this.expired = expired;
    }

    public void setRevoked(final boolean revoked) {
        this.revoked = revoked;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RefreshToken other)) {
            return false;
        }
        return Objects.equals(token, other.token)
                && Objects.equals(createdDate, other.createdDate)
                && Objects.equals(expiryDate, other.expiryDate)
                && Objects.equals(username, other.username)
                && expired == other.expired
                && revoked == other.revoked;
    }

    @Override
    public int hashCode() {
        return Objects.hash(token, createdDate, expiryDate, username, expired, revoked);
    }

    @Override
    public String toString() {
        return "RefreshToken(token=" + token
                + ", createdDate=" + createdDate
                + ", expiryDate=" + expiryDate
                + ", username=" + username
                + ", expired=" + expired
                + ", revoked=" + revoked + ")";
    }

    public static class RefreshTokenBuilder {

        private String token;
        private LocalDateTime createdDate;
        private LocalDateTime expiryDate;
        private String username;
        private boolean expired;
        private boolean revoked;

        RefreshTokenBuilder() {
        }

        public RefreshTokenBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public RefreshTokenBuilder createdDate(final LocalDateTime createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public RefreshTokenBuilder expiryDate(final LocalDateTime expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }

        public RefreshTokenBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public RefreshTokenBuilder expired(final boolean expired) {
            this.expired = expired;
            return this;
        }

        public RefreshTokenBuilder revoked(final boolean revoked) {
            this.revoked = revoked;
            return this;
        }

        public RefreshToken build() {
            return new RefreshToken(token, createdDate, expiryDate, username, expired, revoked);
        }
    }
}
