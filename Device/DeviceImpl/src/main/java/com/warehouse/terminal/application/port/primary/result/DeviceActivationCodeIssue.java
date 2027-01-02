package com.warehouse.terminal.application.port.primary.result;

import java.time.Instant;

import com.warehouse.terminal.domain.vo.ActivationCode;

public record DeviceActivationCodeIssue(ActivationCode activationCode, Instant expiresAt) {
}
