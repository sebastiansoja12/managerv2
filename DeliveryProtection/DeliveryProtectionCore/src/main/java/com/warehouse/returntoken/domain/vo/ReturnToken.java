package com.warehouse.returntoken.domain.vo;

import java.time.Instant;

import org.apache.commons.lang3.StringUtils;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenId;

public class ReturnToken {
    private ReturnTokenId returnTokenId;
    private final String token;
    private ShipmentId shipmentId;
    private Instant expiresAt;
    private Instant createdAt;
    private Instant updatedAt;

    public ReturnToken(final String token) {
        this.token = token;
    }

    public ReturnToken(
            final ReturnTokenId returnTokenId,
            final String token,
            final ShipmentId shipmentId,
            final Instant expiresAt,
            final Instant createdAt,
            final Instant updatedAt
    ) {
        this.returnTokenId = returnTokenId;
        this.token = token;
        this.shipmentId = shipmentId;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ReturnToken empty() {
        return new ReturnToken(StringUtils.EMPTY);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public ReturnTokenId getReturnTokenId() {
        return returnTokenId;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public String getToken() {
        return token;
    }

    public static ReturnToken from(final ReturnTokenEntity returnTokenEntity) {
        return new ReturnToken(returnTokenEntity.getToken());
    }

    public static ReturnTokenBuilder builder() {
        return new ReturnTokenBuilder();
    }

    public static class ReturnTokenBuilder {

        private ReturnTokenId returnTokenId;
        private String token;
        private ShipmentId shipmentId;
        private Instant expiresAt;
        private Instant createdAt;
        private Instant updatedAt;

        ReturnTokenBuilder() {
        }

        public ReturnTokenBuilder returnTokenId(final ReturnTokenId returnTokenId) {
            this.returnTokenId = returnTokenId;
            return this;
        }

        public ReturnTokenBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public ReturnTokenBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ReturnTokenBuilder expiresAt(final Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public ReturnTokenBuilder createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public ReturnTokenBuilder updatedAt(final Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public ReturnToken build() {
            return new ReturnToken(returnTokenId, token, shipmentId, expiresAt, createdAt, updatedAt);
        }
    }
}
