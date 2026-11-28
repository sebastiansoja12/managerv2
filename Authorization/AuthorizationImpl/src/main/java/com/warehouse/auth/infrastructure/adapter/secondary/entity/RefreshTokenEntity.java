package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.*;

@Entity
@Table(name = "refresh_token")
public class RefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token", nullable = false, unique = true)
    private String token;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "expired", nullable = false)
    private boolean expired;

    @Column(name = "username", nullable = false)
    private String username;

    public RefreshTokenEntity() {
    }

    public RefreshTokenEntity(final Long id,
                              final String token,
                              final LocalDateTime createdDate,
                              final LocalDateTime expiryDate,
                              final boolean revoked,
                              final boolean expired,
                              final String username) {
        this.id = id;
        this.token = token;
        this.createdDate = createdDate;
        this.expiryDate = expiryDate;
        this.revoked = revoked;
        this.expired = expired;
        this.username = username;
    }

    public static RefreshTokenEntityBuilder builder() {
        return new RefreshTokenEntityBuilder();
    }

    public Long getId() {
        return id;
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

    public boolean isRevoked() {
        return revoked;
    }

    public boolean isExpired() {
        return expired;
    }

    public String getUsername() {
        return username;
    }

    public void setId(final Long id) {
        this.id = id;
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

    public void setRevoked(final boolean revoked) {
        this.revoked = revoked;
    }

    public void setExpired(final boolean expired) {
        this.expired = expired;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RefreshTokenEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(token, other.token)
                && Objects.equals(createdDate, other.createdDate)
                && Objects.equals(expiryDate, other.expiryDate)
                && revoked == other.revoked
                && expired == other.expired
                && Objects.equals(username, other.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, token, createdDate, expiryDate, revoked, expired, username);
    }

    @Override
    public String toString() {
        return "RefreshTokenEntity(id=" + id
                + ", token=" + token
                + ", createdDate=" + createdDate
                + ", expiryDate=" + expiryDate
                + ", revoked=" + revoked
                + ", expired=" + expired
                + ", username=" + username + ")";
    }

    public static class RefreshTokenEntityBuilder {

        private Long id;
        private String token;
        private LocalDateTime createdDate;
        private LocalDateTime expiryDate;
        private boolean revoked;
        private boolean expired;
        private String username;

        RefreshTokenEntityBuilder() {
        }

        public RefreshTokenEntityBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public RefreshTokenEntityBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public RefreshTokenEntityBuilder createdDate(final LocalDateTime createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public RefreshTokenEntityBuilder expiryDate(final LocalDateTime expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }

        public RefreshTokenEntityBuilder revoked(final boolean revoked) {
            this.revoked = revoked;
            return this;
        }

        public RefreshTokenEntityBuilder expired(final boolean expired) {
            this.expired = expired;
            return this;
        }

        public RefreshTokenEntityBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public RefreshTokenEntity build() {
            return new RefreshTokenEntity(id, token, createdDate, expiryDate, revoked, expired, username);
        }
    }
}
