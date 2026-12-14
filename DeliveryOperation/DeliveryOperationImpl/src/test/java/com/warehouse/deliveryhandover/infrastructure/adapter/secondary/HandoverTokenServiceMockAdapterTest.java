package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;

class HandoverTokenServiceMockAdapterTest {

    private final HandoverTokenServiceMockAdapter adapter = new HandoverTokenServiceMockAdapter();

    @Test
    void shouldAnswerNotIssuedForAnyCode() {
        final ProcessId processId = new ProcessId(UUID.randomUUID());

        assertThat(adapter.redeem(processId, new ShipmentId(1L), new HandoverCode("123456"), false))
                .isEqualTo(HandoverTokenCheck.NOT_ISSUED);
        assertThat(adapter.redeem(processId, new ShipmentId(1L), null, true))
                .isEqualTo(HandoverTokenCheck.NOT_ISSUED);
    }
}
