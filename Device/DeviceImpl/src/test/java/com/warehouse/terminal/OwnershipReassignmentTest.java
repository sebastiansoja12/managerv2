package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.vo.DeviceDraft;
import com.warehouse.terminal.domain.vo.DeviceHardware;
import com.warehouse.terminal.domain.vo.DeviceIdentity;
import com.warehouse.terminal.domain.vo.DeviceLocation;
import com.warehouse.terminal.domain.vo.DeviceNetwork;
import com.warehouse.terminal.domain.vo.DeviceSoftware;

class OwnershipReassignmentTest {

    private static final Instant ASSIGNED_AT = Instant.parse("2026-10-23T12:00:00Z");

    @Test
    void shouldKeepPreviousOwnerWhenDeviceIsReassigned() {
        final OwnershipProfile ownership = ownership();

        ownership.reassignTo(DeviceAccessFixture.OTHER_USER_ID, ASSIGNED_AT);

        assertEquals(DeviceAccessFixture.OTHER_USER_ID, ownership.userId());
        assertEquals(DeviceAccessFixture.OWNER_ID, ownership.previousUserId());
        assertEquals(ASSIGNED_AT, ownership.assignedAt());
        assertNull(ownership.unassignedAt());
    }

    @Test
    void shouldNotOverwritePreviousOwnerWhenSameUserIsAssignedAgain() {
        final OwnershipProfile ownership = ownership();
        ownership.reassignTo(DeviceAccessFixture.OTHER_USER_ID, ASSIGNED_AT);

        ownership.reassignTo(DeviceAccessFixture.OTHER_USER_ID, ASSIGNED_AT.plusSeconds(60));

        assertEquals(DeviceAccessFixture.OWNER_ID, ownership.previousUserId());
        assertEquals(ASSIGNED_AT, ownership.assignedAt());
    }

    @Test
    void shouldMovePreviousOwnerWhenMobileDeviceIsAssignedToAnotherUser() {
        final Device mobile = new DeviceFactory().create(new DeviceDraft(
                new DeviceId("MB:00000000-0000-0000-0000-000000000001"),
                DeviceType.MOBILE, DeviceIdentity.empty(), DeviceHardware.empty(), DeviceSoftware.empty(),
                DeviceNetwork.empty(), DeviceLocation.empty(), ownership(), null, null));

        mobile.assignUser(DeviceAccessFixture.OTHER_USER_ID);

        assertEquals(DeviceAccessFixture.OTHER_USER_ID, mobile.userId());
        assertEquals(DeviceAccessFixture.OWNER_ID, mobile.ownership().previousUserId());
    }

    private OwnershipProfile ownership() {
        return new OwnershipProfile(Instant.parse("2026-01-01T00:00:00Z"), "COURIER", DeviceAccessFixture.DEPARTMENT_CODE,
                null, null, null, DeviceAccessFixture.OWNER_ID, null, DeviceAccessFixture.TENANT_ID,
                DeviceAssignmentMode.PERSONAL);
    }
}
