package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.model.device.Mobile;
import com.warehouse.terminal.domain.model.device.Scanner;
import com.warehouse.terminal.domain.model.device.Terminal;
import com.warehouse.terminal.domain.vo.DeviceDraft;
import com.warehouse.terminal.domain.vo.DeviceHardware;
import com.warehouse.terminal.domain.vo.DeviceIdentity;
import com.warehouse.terminal.domain.vo.DeviceLocation;
import com.warehouse.terminal.domain.vo.DeviceNetwork;
import com.warehouse.terminal.domain.vo.DeviceSoftware;

class DeviceFactoryTest {

    private final DeviceIdentity identity = DeviceIdentity.empty();

    private final DeviceHardware hardware = DeviceHardware.empty();

    private final DeviceSoftware software = new DeviceSoftware("2.4.1", null, null, null, null, null, null, null, null,
            null);

    private final DeviceNetwork network = DeviceNetwork.empty();

    private final DeviceLocation location = DeviceLocation.empty();

    private final OwnershipProfile ownership = OwnershipProfile.initializeOwnership("", DeviceAccessFixture.OWNER_ID,
            DeviceAccessFixture.DEPARTMENT_CODE, null, DeviceAccessFixture.TENANT_ID);

    private final DeviceFactory deviceFactory = new DeviceFactory();

    @Test
    void shouldCreateActiveTerminalWithVersionOfSoftware() {
        final Device device = create(DeviceType.TERMINAL);

        assertInstanceOf(Terminal.class, device);
        assertEquals(DeviceType.TERMINAL, device.deviceType());
        assertNewDevice(device);
        assertSoftwareDevice(device);
    }

    @Test
    void shouldCreateActiveMobileWithVersionOfSoftware() {
        final Device device = create(DeviceType.MOBILE);

        assertInstanceOf(Mobile.class, device);
        assertEquals(DeviceType.MOBILE, device.deviceType());
        assertNewDevice(device);
        assertSoftwareDevice(device);
    }

    @Test
    void shouldCreateActiveScannerWithScanConfigurationAndWithoutVersion() {
        final Scanner scanner = assertInstanceOf(Scanner.class, create(DeviceType.SCANNER));

        assertEquals(DeviceType.SCANNER, scanner.deviceType());
        assertNewDevice(scanner);
        assertEquals(Scanner.ScanType.QRCODE, scanner.scanType());
        assertEquals(Scanner.ScannerType.RING, scanner.scannerType());
        assertNull(scanner.version());
        assertThrows(UnsupportedOperationException.class, scanner::software);
    }

    @Test
    void shouldNotAddDefaultsForMissingValues() {
        final Device device = deviceFactory.create(new DeviceDraft(DeviceAccessFixture.DEVICE_ID, DeviceType.TERMINAL,
                null, null, null, null, null, null, null, null));

        assertNull(device.identity());
        assertNull(device.hardware());
        assertNull(device.software());
        assertNull(device.network());
        assertNull(device.location());
        assertNull(device.ownership());
        assertNull(device.version());
    }

    @Test
    void shouldReturnNoUserAndDepartmentWhenMobileHasNoOwnership() {
        final Device mobile = deviceFactory.create(new DeviceDraft(DeviceAccessFixture.DEVICE_ID, DeviceType.MOBILE,
                null, null, null, null, null, null, null, null));

        assertNull(mobile.userId());
        assertNull(mobile.departmentCode());
    }

    private Device create(final DeviceType deviceType) {
        return deviceFactory.create(new DeviceDraft(DeviceAccessFixture.DEVICE_ID, deviceType, identity, hardware,
                software, network, location, ownership, Scanner.ScanType.QRCODE, Scanner.ScannerType.RING));
    }

    private void assertNewDevice(final Device device) {
        assertEquals(DeviceAccessFixture.DEVICE_ID, device.deviceId());
        assertEquals(DeviceStatus.ACTIVE, device.status());
        assertNotNull(device.externalDeviceId());
        assertNotNull(device.createdAt());
        assertNotNull(device.updatedAt());
        assertSame(identity, device.identity());
        assertSame(hardware, device.hardware());
        assertSame(network, device.network());
        assertSame(ownership, device.ownership());
    }

    private void assertSoftwareDevice(final Device device) {
        assertEquals("2.4.1", device.version());
        assertSame(software, device.software());
        assertSame(location, device.location());
        assertNotNull(device.security());
        assertNotNull(device.lastUpdate());
    }
}
