package com.warehouse.terminal.domain.model;

import java.time.Instant;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.vo.DevicePairId;
import com.warehouse.terminal.domain.vo.DevicePairState;

public class DevicePair {

	private DevicePairId devicePairId;

	private DeviceId deviceId;

	private boolean paired;

	private Instant loginTime;

	private String errorDescription;

	private String pairKey;

	private Instant pairKeyExpiresAt;

	private UserId operatorUserId;

	private Instant operatorSessionExpiresAt;

	private Instant lastSeenAt;

	DevicePair(final DevicePairId devicePairId,
			   final DeviceId deviceId,
			   final String pairKey,
			   final Instant pairKeyExpiresAt) {
		this.devicePairId = devicePairId;
		this.deviceId = deviceId;
		this.paired = true;
		this.loginTime = Instant.now();
		this.errorDescription = StringUtils.EMPTY;
		this.pairKey = pairKey;
		this.pairKeyExpiresAt = pairKeyExpiresAt;
	}

	private DevicePair(final DevicePairState state) {
		this.devicePairId = state.devicePairId();
		this.deviceId = state.deviceId();
		this.paired = state.paired();
		this.loginTime = state.loginTime();
		this.errorDescription = state.errorDescription();
		this.pairKey = state.pairKey();
		this.pairKeyExpiresAt = state.pairKeyExpiresAt();
		this.operatorUserId = state.operatorUserId();
		this.operatorSessionExpiresAt = state.operatorSessionExpiresAt();
		this.lastSeenAt = state.lastSeenAt();
	}

	private DevicePair(final boolean paired) {
		this.paired = paired;
	}

	public static DevicePair rehydrate(final DevicePairState state) {
		return new DevicePair(state);
	}

	public static DevicePair notPaired() {
		return new DevicePair(false);
	}

	public String pairKey() {
		return pairKey;
	}

	public Instant pairKeyExpiresAt() {
		return pairKeyExpiresAt;
	}

	public void expirePairKey(final Instant timestamp) {
		this.pairKeyExpiresAt = timestamp;
	}

	public DevicePairId devicePairId() {
		return devicePairId;
	}

	public DeviceId deviceId() {
		return deviceId;
	}

	public boolean isPaired() {
		return paired;
	}

	public void pair() {
		this.paired = true;
        updateLoginTime();
    }

	public void pair(final String pairKey, final Instant pairKeyExpiresAt) {
		this.pairKey = pairKey;
		this.pairKeyExpiresAt = pairKeyExpiresAt;
		pair();
	}

    public void unpair() {
        this.paired = false;
    }

	public Instant loginTime() {
		return loginTime;
	}

	public void updateLoginTime() {
		this.loginTime = Instant.now();
	}

	public String errorDescription() {
		return errorDescription;
	}

	public void activate(final String pairKey, final Instant pairKeyExpiresAt) {
		pair(pairKey, pairKeyExpiresAt);
		endOperatorSession();
	}

	public void startOperatorSession(final UserId userId, final Instant expiresAt) {
		this.operatorUserId = userId;
		this.operatorSessionExpiresAt = expiresAt;
	}

	public void extendOperatorSession(final Instant now, final Instant expiresAt) {
		if (activeOperator(now).isEmpty() || !expiresAt.isAfter(operatorSessionExpiresAt)) {
			return;
		}
		this.operatorSessionExpiresAt = expiresAt;
	}

	public void endOperatorSession() {
		this.operatorUserId = null;
		this.operatorSessionExpiresAt = null;
	}

	public boolean isOperatorSessionOwnedBy(final UserId userId) {
		return operatorUserId != null && operatorUserId.equals(userId);
	}

	public Optional<UserId> activeOperator(final Instant now) {
		if (operatorUserId == null || operatorSessionExpiresAt == null || !operatorSessionExpiresAt.isAfter(now)) {
			return Optional.empty();
		}
		return Optional.of(operatorUserId);
	}

	public void markSeen(final Instant now) {
		this.lastSeenAt = now;
	}

	public UserId operatorUserId() {
		return operatorUserId;
	}

	public Instant operatorSessionExpiresAt() {
		return operatorSessionExpiresAt;
	}

	public Instant lastSeenAt() {
		return lastSeenAt;
	}

	public boolean containsValidPairKey(final Instant now) {
		return StringUtils.isNotBlank(pairKey)
				&& pairKeyExpiresAt != null
				&& pairKeyExpiresAt.isAfter(now);
	}
}
