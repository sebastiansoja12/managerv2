package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.enumeration.NetworkType;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.vo.DeviceChanges;
import com.warehouse.terminal.domain.vo.DeviceDraft;
import com.warehouse.terminal.domain.vo.DeviceHardware;
import com.warehouse.terminal.domain.vo.DeviceIdentity;
import com.warehouse.terminal.domain.vo.DeviceLocation;
import com.warehouse.terminal.domain.vo.DeviceNetwork;
import com.warehouse.terminal.domain.vo.DeviceSnapshot;
import com.warehouse.terminal.domain.vo.DeviceSoftware;
import com.warehouse.terminal.domain.vo.SecurityProfile;

class DeviceChangesTest {

    private static final UUID HARDWARE_UUID = UUID.fromString("7f0c2f0e-5f0b-4c53-9a53-0a6d1b0f6c11");

    private final DeviceIdentity identity = new DeviceIdentity("asset", "barcode", "external", HARDWARE_UUID, "imei",
            "mac", "mdm", "serial");

    private final DeviceHardware hardware = new DeviceHardware("cpu", true, true, true, true, "Zebra", "TC52", "product",
            4096, true, "1080x1920", 64000);

    private final DeviceSoftware software = new DeviceSoftware("1.0.0", "boot", "build", false, "firmware", null,
            "kernel", "Android", "13", false);

    private final DeviceNetwork network = new DeviceNetwork("bluetooth", "carrier", "10.0.0.1", NetworkType.WIFI,
            "1.1.1.1", false, "sim", true, "ssid");

    private final DeviceLocation location = new DeviceLocation(50.0, 19.0, 200.0, 5.0f, "address", "zone", true, null);

    @Test
    void shouldKeepFieldsMissingFromChanges() {
        final DeviceHardware emptyHardware = DeviceHardware.empty();
        final DeviceSoftware versionedSoftware = DeviceSoftware.of(null, null, "1.0.0");
        final OwnershipProfile ownership = OwnershipProfile.initializeOwnership("OPERATOR", new UserId(1L),
                new DepartmentCode("KT1"), null, new TenantId(1L));
        final Device mobile = new DeviceFactory().create(new DeviceDraft(new DeviceId("MB:changes-1"),
                DeviceType.MOBILE, null, emptyHardware, versionedSoftware, null, null, ownership, null, null));
        final DeviceChanges changes = new DeviceChanges(null, null, DeviceStatus.BLOCKED, null, null, null, null,
                null, null, null, null, null, null);

        mobile.update(changes);

        assertEquals(DeviceStatus.BLOCKED, mobile.status());
        assertSame(emptyHardware, mobile.hardware());
        assertSame(ownership, mobile.ownership());
        assertEquals(new UserId(1L), mobile.userId());
        assertEquals("1.0.0", mobile.version());
    }

    @ParameterizedTest
    @EnumSource(value = DeviceType.class, names = {"MOBILE", "TERMINAL", "SCANNER"})
    void shouldMergeIdentityHardwareAndNetwork(final DeviceType deviceType) {
        final Device device = device(deviceType);

        device.updateIdentity(new DeviceIdentity(null, null, null, null, null, null, null, "serial-2"));
        device.updateHardware(DeviceHardware.of(null, "TC53"));
        device.updateNetwork(new DeviceNetwork(null, null, "10.0.0.2", null, null, null, null, null, null));

        assertEquals(new DeviceIdentity("asset", "barcode", "external", HARDWARE_UUID, "imei", "mac", "mdm", "serial-2"),
                device.identity());
        assertEquals(new DeviceHardware("cpu", true, true, true, true, "Zebra", "TC53", "product", 4096, true,
                "1080x1920", 64000), device.hardware());
        assertEquals(new DeviceNetwork("bluetooth", "carrier", "10.0.0.2", NetworkType.WIFI, "1.1.1.1", false, "sim",
                true, "ssid"), device.network());
    }

    @ParameterizedTest
    @EnumSource(value = DeviceType.class, names = {"MOBILE", "TERMINAL"})
    void shouldMergeSoftwareSecurityAndLocation(final DeviceType deviceType) {
        final Device device = device(deviceType);

        device.updateSoftware(DeviceSoftware.of(null, "14", "1.1.0"));
        device.updateSecurity(new SecurityProfile(null, null, null, true, null, null, null, null, "policy", null));
        device.updateLocation(new DeviceLocation(51.0, null, null, null, null, null, null, null));

        assertEquals(new DeviceSoftware("1.1.0", "boot", "build", false, "firmware", null, "kernel", "Android", "14",
                false), device.software());
        assertEquals("1.1.0", device.version());
        assertEquals(new SecurityProfile(false, null, false, true, 0, null, false, false, "policy", false),
                device.security());
        assertEquals(new DeviceLocation(51.0, 19.0, 200.0, 5.0f, "address", "zone", true, null), device.location());
    }

    @ParameterizedTest
    @EnumSource(value = DeviceType.class, names = {"MOBILE", "TERMINAL"})
    void shouldChangeOnlyApplicationVersionOfSoftware(final DeviceType deviceType) {
        final Device device = device(deviceType);

        device.updateVersion("2.0.0");

        assertEquals("2.0.0", device.version());
        assertEquals(new DeviceSoftware("2.0.0", "boot", "build", false, "firmware", null, "kernel", "Android", "13",
                false), device.software());
    }

    @Test
    void shouldNotChangeSnapshotTakenBeforeUpdate() {
        final Device device = device(DeviceType.MOBILE);
        final DeviceSnapshot snapshot = device.toSnapshot();

        device.updateHardware(DeviceHardware.of(null, "TC53"));

        assertEquals("TC52", snapshot.hardware().model());
    }

    private Device device(final DeviceType deviceType) {
        final OwnershipProfile ownership = OwnershipProfile.initializeOwnership("OPERATOR", new UserId(1L),
                new DepartmentCode("KT1"), null, new TenantId(1L));
        return new DeviceFactory().create(new DeviceDraft(new DeviceId("DV:merge-1"), deviceType, identity,
                hardware, software, network, location, ownership, Scanner.ScanType.QRCODE, Scanner.ScannerType.RING));
    }
}
