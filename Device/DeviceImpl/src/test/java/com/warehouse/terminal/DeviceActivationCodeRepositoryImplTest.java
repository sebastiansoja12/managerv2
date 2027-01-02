package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.terminal.domain.model.DeviceActivationCode;
import com.warehouse.terminal.domain.vo.DeviceActivationCodeId;
import com.warehouse.terminal.infrastructure.adapter.secondary.DeviceActivationCodeReadRepository;
import com.warehouse.terminal.infrastructure.adapter.secondary.DeviceActivationCodeRepositoryImpl;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DeviceActivationCodeEntity;

class DeviceActivationCodeRepositoryImplTest {

    private final DeviceActivationCodeReadRepository readRepository = mock(DeviceActivationCodeReadRepository.class);

    private final DeviceActivationCodeRepositoryImpl repository = new DeviceActivationCodeRepositoryImpl(readRepository);

    @Test
    void shouldRestoreEveryFieldOfUsedActivationCode() {
        final UUID activationCodeId = UUID.randomUUID();
        final Instant createdAt = Instant.parse("2027-01-02T08:00:00Z");
        final Instant expiresAt = Instant.parse("2027-01-02T08:15:00Z");
        final Instant usedAt = Instant.parse("2027-01-02T08:05:00Z");
        when(readRepository.findByCodeHash("hash")).thenReturn(Optional.of(new DeviceActivationCodeEntity(
                activationCodeId, DeviceAccessFixture.DEVICE_ID, DeviceAccessFixture.OWNER_ID.value(),
                DeviceAccessFixture.TENANT_ID.value(), DeviceAccessFixture.DEPARTMENT_CODE.value(), "hash", createdAt,
                expiresAt, usedAt)));

        final DeviceActivationCode restored = repository.findByCodeHash("hash").orElseThrow();

        assertEquals(new DeviceActivationCodeId(activationCodeId), restored.activationCodeId());
        assertEquals(DeviceAccessFixture.DEVICE_ID, restored.deviceId());
        assertEquals(DeviceAccessFixture.OWNER_ID, restored.userId());
        assertEquals(DeviceAccessFixture.TENANT_ID, restored.tenantId());
        assertEquals(DeviceAccessFixture.DEPARTMENT_CODE, restored.departmentCode());
        assertEquals("hash", restored.codeHash());
        assertEquals(createdAt, restored.createdAt());
        assertEquals(expiresAt, restored.expiresAt());
        assertEquals(usedAt, restored.usedAt());
        assertFalse(restored.isUsable(createdAt));
    }
}
