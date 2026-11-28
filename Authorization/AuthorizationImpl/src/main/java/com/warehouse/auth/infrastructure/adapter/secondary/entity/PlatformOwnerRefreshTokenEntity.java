package com.warehouse.auth.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.PlatformOwnerId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "platform_owner_refresh_tokens")
public class PlatformOwnerRefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token", nullable = false, unique = true)
    private String token;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "platform_owner_id", nullable = false))
    private PlatformOwnerId platformOwnerId;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    public PlatformOwnerRefreshTokenEntity() {
    }

    public PlatformOwnerRefreshTokenEntity(final Long id,
                                           final String token,
                                           final PlatformOwnerId platformOwnerId,
                                           final LocalDateTime createdDate,
                                           final LocalDateTime expiryDate) {
        this.id = id;
        this.token = token;
        this.platformOwnerId = platformOwnerId;
        this.createdDate = createdDate;
        this.expiryDate = expiryDate;
    }

    public static PlatformOwnerRefreshTokenEntityBuilder builder() {
        return new PlatformOwnerRefreshTokenEntityBuilder();
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public PlatformOwnerId getPlatformOwnerId() {
        return platformOwnerId;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    public void setPlatformOwnerId(final PlatformOwnerId platformOwnerId) {
        this.platformOwnerId = platformOwnerId;
    }

    public void setCreatedDate(final LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public void setExpiryDate(final LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlatformOwnerRefreshTokenEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(token, other.token)
                && Objects.equals(platformOwnerId, other.platformOwnerId)
                && Objects.equals(createdDate, other.createdDate)
                && Objects.equals(expiryDate, other.expiryDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, token, platformOwnerId, createdDate, expiryDate);
    }

    @Override
    public String toString() {
        return "PlatformOwnerRefreshTokenEntity(id=" + id
                + ", token=" + token
                + ", platformOwnerId=" + platformOwnerId
                + ", createdDate=" + createdDate
                + ", expiryDate=" + expiryDate + ")";
    }

    public static class PlatformOwnerRefreshTokenEntityBuilder {

        private Long id;
        private String token;
        private PlatformOwnerId platformOwnerId;
        private LocalDateTime createdDate;
        private LocalDateTime expiryDate;

        PlatformOwnerRefreshTokenEntityBuilder() {
        }

        public PlatformOwnerRefreshTokenEntityBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public PlatformOwnerRefreshTokenEntityBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public PlatformOwnerRefreshTokenEntityBuilder platformOwnerId(final PlatformOwnerId platformOwnerId) {
            this.platformOwnerId = platformOwnerId;
            return this;
        }

        public PlatformOwnerRefreshTokenEntityBuilder createdDate(final LocalDateTime createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public PlatformOwnerRefreshTokenEntityBuilder expiryDate(final LocalDateTime expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }

        public PlatformOwnerRefreshTokenEntity build() {
            return new PlatformOwnerRefreshTokenEntity(id, token, platformOwnerId, createdDate, expiryDate);
        }
    }
}
