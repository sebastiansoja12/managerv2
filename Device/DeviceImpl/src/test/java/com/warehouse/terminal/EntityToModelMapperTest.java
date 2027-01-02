package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.domain.model.device.Mobile;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.DevicePairId;
import com.warehouse.terminal.domain.vo.DevicePairState;
import com.warehouse.terminal.domain.vo.DeviceSnapshot;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DeviceEntityState;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DevicePairEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.MobileEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.ScannerEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.TerminalEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;

class EntityToModelMapperTest {

    private static final ExternalId<String> EXTERNAL_ID = new ExternalId<>("external-1");

    private static final Instant CREATED_AT = Instant.parse("2027-01-01T08:00:00Z");

    private static final Instant UPDATED_AT = Instant.parse("2027-01-01T09:00:00Z");

    private static final Instant LAST_UPDATE = Instant.parse("2027-01-01T10:00:00Z");

    private final EntityToModelMapper mapper = new EntityToModelMapper();

    @Test
    void shouldRestoreEveryFieldOfDevicePair() {
        final DevicePair fixture = DeviceAccessFixture.devicePair();
        final DevicePair source = DevicePair.rehydrate(new DevicePairState(fixture.devicePairId(), fixture.deviceId(),
                fixture.isPaired(), fixture.loginTime(), "last error", fixture.pairKey(), fixture.pairKeyExpiresAt(),
                null, null, null));
        source.startOperatorSession(new UserId(202L), Instant.parse("2027-01-03T10:00:00Z"));
        source.markSeen(Instant.parse("2027-01-02T09:00:00Z"));

        final DevicePair restored = mapper.map(DevicePairEntity.from(source));

        assertEquals(new DevicePairId(1L), restored.devicePairId());
        assertEquals(DeviceAccessFixture.DEVICE_ID, restored.deviceId());
        assertTrue(restored.isPaired());
        assertEquals(source.loginTime(), restored.loginTime());
        assertEquals("last error", restored.errorDescription());
        assertEquals(DeviceAccessFixture.PAIR_KEY, restored.pairKey());
        assertEquals(source.pairKeyExpiresAt(), restored.pairKeyExpiresAt());
        assertEquals(new UserId(202L), restored.operatorUserId());
        assertEquals(Instant.parse("2027-01-03T10:00:00Z"), restored.operatorSessionExpiresAt());
        assertEquals(Instant.parse("2027-01-02T09:00:00Z"), restored.lastSeenAt());
    }

    @Test
    void shouldRestoreTerminalWithoutSoftwareAndVersion() {
        final TerminalEntity entity = new TerminalEntity(new DeviceEntityState(
                DeviceAccessFixture.DEVICE_ID,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null));

        final Terminal restored = mapper.map(entity);

        assertEquals(DeviceAccessFixture.DEVICE_ID, restored.deviceId());
        assertNotNull(restored.externalDeviceId().value());
        assertEquals(DeviceType.TERMINAL, restored.deviceType());
        assertEquals(DeviceStatus.BLOCKED, restored.status());
        assertNotNull(restored.identity());
        assertNotNull(restored.hardware());
        assertNull(restored.software().appVersion());
        assertNotNull(restored.network());
        assertNotNull(restored.security());
        assertNotNull(restored.location());
        assertNull(restored.userId());
        assertNull(restored.version());
        assertNull(restored.createdAt());
        assertNull(restored.updatedAt());
        assertNull(restored.lastUpdate());
    }

    @Test
    void shouldRestoreStoredStateOfTerminal() {
        final TerminalEntity entity = new TerminalEntity(new DeviceEntityState(
                DeviceAccessFixture.DEVICE_ID,
                EXTERNAL_ID,
                DeviceType.MOBILE,
                DeviceStatus.LOST,
                CREATED_AT,
                UPDATED_AT,
                DeviceAccessFixture.OWNER_ID,
                DeviceAccessFixture.DEPARTMENT_CODE,
                "2.4.1",
                LAST_UPDATE,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null));
        entity.assignTenant(DeviceAccessFixture.TENANT_ID);

        final Terminal restored = mapper.map(entity);

        assertEquals(EXTERNAL_ID, restored.externalDeviceId());
        assertEquals(DeviceType.MOBILE, restored.deviceType());
        assertEquals(DeviceStatus.LOST, restored.status());
        assertEquals(DeviceAccessFixture.OWNER_ID, restored.userId());
        assertEquals(DeviceAccessFixture.DEPARTMENT_CODE, restored.departmentCode());
        assertEquals(DeviceAccessFixture.TENANT_ID, restored.tenantId());
        assertEquals("2.4.1", restored.version());
        assertEquals(CREATED_AT, restored.createdAt());
        assertEquals(UPDATED_AT, restored.updatedAt());
        assertEquals(LAST_UPDATE, restored.lastUpdate());
    }

    @Test
    void shouldRestoreStoredStateOfMobile() {
        final MobileEntity entity = new MobileEntity(new DeviceEntityState(
                DeviceAccessFixture.DEVICE_ID,
                EXTERNAL_ID,
                null,
                DeviceStatus.ACTIVE,
                CREATED_AT,
                UPDATED_AT,
                null,
                null,
                "2.4.1",
                LAST_UPDATE,
                null,
                null,
                null,
                null,
                Set.of("manager"),
                null,
                null,
                null,
                null,
                null,
                null));

        final Mobile restored = mapper.map(entity);

        assertEquals(EXTERNAL_ID, restored.externalDeviceId());
        assertEquals(DeviceType.MOBILE, restored.deviceType());
        assertEquals(DeviceStatus.ACTIVE, restored.status());
        assertEquals(Set.of("manager"), restored.software().installedApps());
        assertEquals("2.4.1", restored.version());
        assertEquals(CREATED_AT, restored.createdAt());
        assertEquals(UPDATED_AT, restored.updatedAt());
        assertEquals(LAST_UPDATE, restored.lastUpdate());
    }

    @Test
    void shouldRestoreScannerWithScanConfigurationAndWithoutSoftware() {
        final ScannerEntity entity = new ScannerEntity(new DeviceEntityState(
                DeviceAccessFixture.DEVICE_ID,
                EXTERNAL_ID,
                DeviceType.SCANNER,
                DeviceStatus.ACTIVE,
                CREATED_AT,
                UPDATED_AT,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                Scanner.ScanType.QRCODE,
                Scanner.ScannerType.RING));

        final Scanner restored = mapper.map(entity);

        assertEquals(EXTERNAL_ID, restored.externalDeviceId());
        assertEquals(DeviceType.SCANNER, restored.deviceType());
        assertEquals(DeviceStatus.ACTIVE, restored.status());
        assertEquals(Scanner.ScanType.QRCODE, restored.scanType());
        assertEquals(Scanner.ScannerType.RING, restored.scannerType());
        assertEquals(CREATED_AT, restored.createdAt());
        assertEquals(UPDATED_AT, restored.updatedAt());
        assertEquals(UPDATED_AT, restored.lastUpdate());
        assertThrows(UnsupportedOperationException.class, restored::software);
        final DeviceSnapshot snapshot = restored.toSnapshot();
        assertNull(snapshot.software());
        assertNull(snapshot.security());
        assertNull(snapshot.location());
        assertNull(snapshot.version());
    }

    @Test
    void shouldRestoreScannerWithoutDefaultsForMissingValues() {
        final ScannerEntity entity = new ScannerEntity(new DeviceEntityState(
                DeviceAccessFixture.DEVICE_ID,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null));

        final Scanner restored = mapper.map(entity);

        assertEquals(DeviceAccessFixture.DEVICE_ID, restored.deviceId());
        assertNull(restored.externalDeviceId());
        assertNull(restored.deviceType());
        assertNull(restored.status());
        assertNull(restored.scanType());
        assertNull(restored.scannerType());
        assertNull(restored.createdAt());
        assertNull(restored.updatedAt());
    }
}
