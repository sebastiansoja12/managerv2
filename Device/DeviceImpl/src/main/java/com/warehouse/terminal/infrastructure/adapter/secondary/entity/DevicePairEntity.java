package com.warehouse.terminal.infrastructure.adapter.secondary.entity;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.DevicePairId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "device_pair")
public class DevicePairEntity {

    @Id
    @Column(name = "device_pair_id", unique = true, nullable = false)
    private Long devicePairId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "device_id"))
    private DeviceId deviceId;

    @Column(name = "paired")
    private boolean paired;

    @Column(name = "pair_time")
    private Instant loginTime;

    @Column(name = "error_description")
    private String errorDescription;

    @Column(name = "pair_key")
    private String pairKey;

    @Column(name = "pair_key_expires_at")
    private Instant pairKeyExpiresAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "operator_user_id"))
    private UserId operatorUserId;

    @Column(name = "operator_session_expires_at")
    private Instant operatorSessionExpiresAt;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    protected DevicePairEntity() {
    }

    public DevicePairEntity(final Long devicePairId,
                            final DeviceId deviceId,
                            final boolean paired,
                            final Instant loginTime,
                            final String errorDescription,
                            final String pairKey,
                            final Instant pairKeyExpiresAt) {
        this.devicePairId = devicePairId;
        this.deviceId = deviceId;
        this.paired = paired;
        this.loginTime = loginTime;
        this.errorDescription = errorDescription;
        this.pairKey = pairKey;
        this.pairKeyExpiresAt = pairKeyExpiresAt;
    }

    public DevicePairEntity(final DeviceId deviceId) {
        this.deviceId = deviceId;
        this.paired = true;
        this.loginTime = Instant.now();
        this.errorDescription = "";
        this.pairKey = "pairKey";
    }

    public DevicePairEntity(final DevicePairId devicePairId,
                            final DeviceId deviceId,
                            final boolean paired,
                            final Instant loginTime,
                            final String errorDescription,
                            final String pairKey,
                            final Instant pairKeyExpiresAt) {
        this.devicePairId = devicePairId.value();
        this.deviceId = deviceId;
        this.paired = paired;
        this.loginTime = loginTime;
        this.errorDescription = errorDescription;
        this.pairKey = pairKey;
        this.pairKeyExpiresAt = pairKeyExpiresAt;
    }

    public DevicePairEntity(final DeviceId deviceId, final String errorDescription) {
        this.deviceId = deviceId;
        this.paired = false;
        this.loginTime = Instant.now();
        this.errorDescription = errorDescription;
    }

    public static DevicePairEntity from(final DevicePair devicePair, final Terminal terminal) {
        final DevicePairEntity entity = new DevicePairEntity(
                devicePair.devicePairId(),
                terminal.deviceId(),
                devicePair.isPaired(),
                devicePair.loginTime(),
                devicePair.errorDescription(),
                devicePair.pairKey(),
                devicePair.pairKeyExpiresAt());
        entity.applyOperatorSession(devicePair.operatorUserId(), devicePair.operatorSessionExpiresAt(),
                devicePair.lastSeenAt());
        return entity;
    }

    public static DevicePairEntity from(final DevicePair devicePair) {
        final DevicePairEntity entity = new DevicePairEntity(
                devicePair.devicePairId(),
                devicePair.deviceId(),
                devicePair.isPaired(),
                devicePair.loginTime(),
                devicePair.errorDescription(),
                devicePair.pairKey(),
                devicePair.pairKeyExpiresAt());
        entity.applyOperatorSession(devicePair.operatorUserId(), devicePair.operatorSessionExpiresAt(),
                devicePair.lastSeenAt());
        return entity;
    }

    private void applyOperatorSession(final UserId operatorUserId,
                                      final Instant operatorSessionExpiresAt,
                                      final Instant lastSeenAt) {
        this.operatorUserId = operatorUserId;
        this.operatorSessionExpiresAt = operatorSessionExpiresAt;
        this.lastSeenAt = lastSeenAt;
    }

    public Long getDevicePairId() {
        return devicePairId;
    }

    public DeviceId getDeviceId() {
        return deviceId;
    }

    public Boolean isPaired() {
        return paired;
    }

    public Instant getLoginTime() {
        return loginTime;
    }

    public String getErrorDescription() {
        return errorDescription;
    }

    public String getPairKey() {
        return pairKey;
    }

    public Instant getPairKeyExpiresAt() {
        return pairKeyExpiresAt;
    }

    public UserId getOperatorUserId() {
        return operatorUserId;
    }

    public Instant getOperatorSessionExpiresAt() {
        return operatorSessionExpiresAt;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }
}
