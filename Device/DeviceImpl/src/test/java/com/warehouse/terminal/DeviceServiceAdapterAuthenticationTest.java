package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.terminal.application.port.primary.DeviceAccessPortImpl;
import com.warehouse.terminal.application.port.secondary.DepartmentRepository;
import com.warehouse.terminal.application.port.secondary.DeviceGenericRepository;
import com.warehouse.terminal.application.port.secondary.DevicePairRepository;
import com.warehouse.terminal.application.port.secondary.DeviceSettingsRepository;
import com.warehouse.terminal.application.port.secondary.UserRepository;
import com.warehouse.terminal.application.service.DeviceGenericServiceImpl;
import com.warehouse.terminal.application.service.DeviceOwnerLookup;
import com.warehouse.terminal.application.service.DevicePairServiceImpl;
import com.warehouse.terminal.application.service.UserServiceImpl;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Department;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.domain.model.DevicePairFactory;
import com.warehouse.terminal.domain.service.DevicePairKeyService;
import com.warehouse.terminal.domain.vo.DevicePairKey;
import com.warehouse.terminal.domain.vo.User;
import com.warehouse.terminal.dto.DeviceAccessDto;
import com.warehouse.terminal.infrastructure.adapter.primary.DeviceServiceAdapter;
import com.warehouse.terminal.response.DeviceAuthenticationResponseDto;

@ExtendWith(MockitoExtension.class)
class DeviceServiceAdapterAuthenticationTest {

    @Mock
    private DevicePairRepository devicePairRepository;

    @Mock
    private DeviceGenericRepository deviceGenericRepository;

    @Mock
    private DeviceSettingsRepository deviceSettingsRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private TenantContext tenantContext;

    private DeviceServiceAdapter deviceServiceAdapter;

    @BeforeEach
    void setUp() {
        final DevicePairServiceImpl devicePairService = new DevicePairServiceImpl(devicePairRepository,
                new DevicePairKeyService("pair-key-secret"), new DevicePairFactory(), Duration.ofDays(180),
                Duration.ofHours(12));
        final DeviceGenericServiceImpl deviceGenericService = new DeviceGenericServiceImpl(deviceGenericRepository,
                deviceSettingsRepository, domainEventPublisher);
        final DeviceOwnerLookup deviceOwnerLookup = new DeviceOwnerLookup(new UserServiceImpl(userRepository),
                departmentRepository, tenantContext);
        this.deviceServiceAdapter = new DeviceServiceAdapter(new DeviceAccessPortImpl(devicePairService,
                deviceGenericService, deviceOwnerLookup, Clock.systemUTC()), Clock.systemUTC());
    }

    @Test
    void shouldAuthenticateSharedDeviceWithoutOperatorWhenNobodySignedIn() {
        givenDevice(DeviceAssignmentMode.SHARED, DeviceAccessFixture.devicePair());

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertTrue(authentication.value());
        assertNull(authentication.userId());
    }

    @Test
    void shouldAuthenticateSharedDeviceAsSignedInOperator() {
        givenDevice(DeviceAssignmentMode.SHARED, DeviceAccessFixture.devicePairWithOperator(
                DeviceAccessFixture.OTHER_USER_ID, Instant.now().plus(Duration.ofHours(1))));

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertEquals(DeviceAccessFixture.OTHER_USER_ID.value(), authentication.userId().value());
    }

    @Test
    void shouldIgnoreExpiredOperatorSessionOnSharedDevice() {
        givenDevice(DeviceAssignmentMode.SHARED, DeviceAccessFixture.devicePairWithOperator(
                DeviceAccessFixture.OTHER_USER_ID, Instant.now().minus(Duration.ofMinutes(1))));

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertTrue(authentication.value());
        assertNull(authentication.userId());
    }

    @Test
    void shouldReturnUsernameAndDepartmentIdResolvedInDeviceTenant() {
        givenDevice(DeviceAssignmentMode.PERSONAL, DeviceAccessFixture.devicePair());
        when(tenantContext.runAs(eq(DeviceAccessFixture.TENANT_ID), ArgumentMatchers.<Supplier<Object>>any()))
                .thenAnswer(invocation -> invocation.<Supplier<Object>>getArgument(1).get());
        when(userRepository.findById(DeviceAccessFixture.OWNER_ID)).thenReturn(new User(DeviceAccessFixture.OWNER_ID,
                DeviceAccessFixture.DEPARTMENT_CODE, new Username("jkowalski"), DeviceAccessFixture.TENANT_ID));
        when(departmentRepository.findByDepartmentCode(DeviceAccessFixture.DEPARTMENT_CODE)).thenReturn(
                new Department(new DepartmentId(33L), DeviceAccessFixture.DEPARTMENT_CODE, 50.26, 19.02));

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertEquals("jkowalski", authentication.username().value());
        assertEquals(new DepartmentId(33L), authentication.departmentId());
    }

    @Test
    void shouldRefuseUnknownPairKey() {
        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey("unknown-key");

        assertEquals(DeviceAuthenticationResponseDto.invalid(), authentication);
        verifyNoInteractions(deviceGenericRepository);
    }

    @Test
    void shouldRefuseExpiredPairKey() {
        final DevicePair devicePair = DeviceAccessFixture.devicePair();
        devicePair.expirePairKey(Instant.now().minus(Duration.ofMinutes(1)));
        when(devicePairRepository.findByPairKey(new DevicePairKey(DeviceAccessFixture.PAIR_KEY).hash()))
                .thenReturn(Optional.of(devicePair));

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertEquals(DeviceAuthenticationResponseDto.invalid(), authentication);
        verifyNoInteractions(deviceGenericRepository);
    }

    @Test
    void shouldAuthenticatePersonalDeviceAsOwnerWithoutSession() {
        givenDevice(DeviceAssignmentMode.PERSONAL, DeviceAccessFixture.devicePair());

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertEquals(DeviceAccessFixture.OWNER_ID.value(), authentication.userId().value());
    }

    @Test
    void shouldExposeAssignmentModeAndActiveOperatorInDeviceAccess() {
        final Device device = DeviceAccessFixture.device(DeviceStatus.ACTIVE, DeviceAssignmentMode.SHARED);
        final Instant sessionExpiresAt = Instant.now().plus(Duration.ofHours(1));
        final DevicePair devicePair = DeviceAccessFixture.devicePairWithOperator(DeviceAccessFixture.OTHER_USER_ID,
                sessionExpiresAt);
        devicePair.markSeen(Instant.parse("2026-10-23T08:00:00Z"));
        when(deviceGenericRepository.findAll()).thenReturn(List.of(device));
        when(devicePairRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(devicePair));

        final DeviceAccessDto access = deviceServiceAdapter.findAllAccess().getFirst();

        assertEquals("SHARED", access.assignmentMode());
        assertEquals(DeviceAccessFixture.OTHER_USER_ID.value(), access.operatorUserId());
        assertEquals(sessionExpiresAt, access.operatorSessionExpiresAt());
        assertEquals(Instant.parse("2026-10-23T08:00:00Z"), access.lastSeenAt());
    }

    @Test
    void shouldHideExpiredOperatorSessionInDeviceAccess() {
        final Device device = DeviceAccessFixture.device(DeviceStatus.ACTIVE, DeviceAssignmentMode.SHARED);
        final DevicePair devicePair = DeviceAccessFixture.devicePairWithOperator(DeviceAccessFixture.OTHER_USER_ID,
                Instant.now().minus(Duration.ofMinutes(1)));
        when(deviceGenericRepository.findAll()).thenReturn(List.of(device));
        when(devicePairRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(devicePair));

        final DeviceAccessDto access = deviceServiceAdapter.findAllAccess().getFirst();

        assertNull(access.operatorUserId());
        assertNull(access.operatorSessionExpiresAt());
    }

    @Test
    void shouldRefuseBlankPairKeyWithoutLookingForDevice() {
        final DeviceAuthenticationResponseDto authentication = deviceServiceAdapter.authenticateByPairKey("  ");

        assertEquals(DeviceAuthenticationResponseDto.invalid(), authentication);
        verifyNoInteractions(devicePairRepository, deviceGenericRepository);
    }

    @Test
    void shouldRefuseInactiveDevice() {
        givenDevice(DeviceStatus.LOST, DeviceAssignmentMode.PERSONAL, DeviceAccessFixture.devicePair());

        final DeviceAuthenticationResponseDto authentication =
                deviceServiceAdapter.authenticateByPairKey(DeviceAccessFixture.PAIR_KEY);

        assertFalse(authentication.value());
        assertEquals(DeviceAuthenticationResponseDto.invalid(), authentication);
    }

    private void givenDevice(final DeviceAssignmentMode assignmentMode, final DevicePair devicePair) {
        givenDevice(DeviceStatus.ACTIVE, assignmentMode, devicePair);
    }

    private void givenDevice(final DeviceStatus status,
                             final DeviceAssignmentMode assignmentMode,
                             final DevicePair devicePair) {
        final Device device = DeviceAccessFixture.device(status, assignmentMode);
        when(devicePairRepository.findByPairKey(new DevicePairKey(DeviceAccessFixture.PAIR_KEY).hash()))
                .thenReturn(Optional.of(devicePair));
        when(deviceGenericRepository.findByIdForAuthentication(DeviceAccessFixture.DEVICE_ID))
                .thenReturn(Optional.of(device));
    }
}
