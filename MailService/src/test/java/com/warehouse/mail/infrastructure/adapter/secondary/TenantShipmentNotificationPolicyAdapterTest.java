package com.warehouse.mail.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.mail.domain.vo.ShipmentNotificationPolicy;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationChannelDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationConfigurationDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TenantShipmentNotificationPolicyAdapterTest {

    private static final TenantId TENANT_ID = TenantId.of(3L);

    private final TenantConfigurationApiService tenantConfigurationApiService =
            mock(TenantConfigurationApiService.class);
    private final TenantShipmentNotificationPolicyAdapter adapter =
            new TenantShipmentNotificationPolicyAdapter(tenantConfigurationApiService);

    @Test
    void shouldFollowTenantMilestoneFlagsWhenEmailChannelIsEnabled() {
        when(tenantConfigurationApiService.getShipmentNotificationConfiguration(TENANT_ID))
                .thenReturn(configuration(ShipmentNotificationChannelDto.BOTH));

        assertEquals(new ShipmentNotificationPolicy(true, false, true, true), adapter.policyFor(TENANT_ID));
    }

    @Test
    void shouldNotEmailRecipientWhenTenantUsesSmsOnly() {
        when(tenantConfigurationApiService.getShipmentNotificationConfiguration(TENANT_ID))
                .thenReturn(configuration(ShipmentNotificationChannelDto.SMS));

        assertEquals(new ShipmentNotificationPolicy(false, false, false, true), adapter.policyFor(TENANT_ID));
    }

    @Test
    void shouldNotNotifySenderAboutExceptionWhenTenantTurnedItOff() {
        when(tenantConfigurationApiService.getShipmentNotificationConfiguration(TENANT_ID))
                .thenReturn(new ShipmentNotificationConfigurationDto(true, true, true, false,
                        ShipmentNotificationChannelDto.BOTH));

        assertEquals(new ShipmentNotificationPolicy(true, true, true, false), adapter.policyFor(TENANT_ID));
    }

    @Test
    void shouldNotRestrictEventsWithoutTenant() {
        assertEquals(ShipmentNotificationPolicy.unrestricted(), adapter.policyFor(null));
        verifyNoInteractions(tenantConfigurationApiService);
    }

    private static ShipmentNotificationConfigurationDto configuration(final ShipmentNotificationChannelDto channel) {
        return new ShipmentNotificationConfigurationDto(true, false, true, true, channel);
    }
}
