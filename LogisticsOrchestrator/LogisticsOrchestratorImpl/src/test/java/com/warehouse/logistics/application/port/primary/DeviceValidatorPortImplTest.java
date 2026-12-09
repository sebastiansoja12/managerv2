package com.warehouse.logistics.application.port.primary;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.secondary.CurrentUserServicePort;
import com.warehouse.logistics.application.port.secondary.DeviceAgentServicePort;
import com.warehouse.commonassets.enumeration.TerminalUserRole;
import com.warehouse.logistics.domain.exception.TerminalProcessNotAllowedException;
import com.warehouse.terminal.DeviceInformation;

class DeviceValidatorPortImplTest {

    private final DeviceAgentServicePort deviceAgentServicePort = mock(DeviceAgentServicePort.class);

    private final CurrentUserServicePort currentUserServicePort = mock(CurrentUserServicePort.class);

    private final DeviceValidatorPortImpl port = new DeviceValidatorPortImpl(deviceAgentServicePort,
            currentUserServicePort);

    @ParameterizedTest
    @CsvSource({
            "WAREHOUSE, ACCEPT",
            "WAREHOUSE, PALLET_SCAN",
            "WAREHOUSE, PALLET_UNLOAD",
            "WAREHOUSE, OUT_FOR_DELIVERY",
            "SUPPLIER, COLLECT",
            "SUPPLIER, HANDOVER",
            "SUPPLIER, REJECT",
            "MANAGER, ACCEPT",
            "USER, REJECT"
    })
    void shouldValidateDeviceWhenRoleIsAllowedToRunProcess(final TerminalUserRole role, final ProcessType processType) {
        when(currentUserServicePort.currentTerminalUserRole()).thenReturn(role);

        port.validateDevice(new ProcessId(UUID.randomUUID()), processType, mock(DeviceInformation.class));

        verify(deviceAgentServicePort).validateDevice(any());
    }

    @ParameterizedTest
    @CsvSource({
            "WAREHOUSE, COLLECT",
            "WAREHOUSE, HANDOVER",
            "WAREHOUSE, REJECT",
            "WAREHOUSE, RETURN",
            "WAREHOUSE, MISS",
            "SUPPLIER, ACCEPT",
            "SUPPLIER, PALLET_SCAN",
            "NONE, COLLECT"
    })
    void shouldRefuseProcessNotAllowedForRole(final TerminalUserRole role, final ProcessType processType) {
        when(currentUserServicePort.currentTerminalUserRole()).thenReturn(role);

        assertThatThrownBy(() -> port.validateDevice(new ProcessId(UUID.randomUUID()), processType, mock(DeviceInformation.class)))
                .isInstanceOf(TerminalProcessNotAllowedException.class)
                .hasMessageContaining(role.name())
                .hasMessageContaining(processType.name());
        verify(deviceAgentServicePort, never()).validateDevice(any());
    }
}
