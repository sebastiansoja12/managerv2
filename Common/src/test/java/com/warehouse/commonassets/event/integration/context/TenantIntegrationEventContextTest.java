package com.warehouse.commonassets.event.integration.context;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class TenantIntegrationEventContextTest {

    private static final TenantDetails TENANT = new TenantDetails(TenantId.of(7L), new UserId(11L),
            new DepartmentId(13L));
    private static final IntegrationEvent EVENT = new IntegrationEvent() {
    };

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void shouldContributeTenantHeadersOfCurrentContext() {
        assertThat(context(Optional.of(TENANT)).attributes(EVENT))
                .isEqualTo(Map.of("tenantId", "7", "userId", "11", "departmentId", "13"));
    }

    @Test
    void shouldContributeNothingWithoutTenantContext() {
        assertThat(context(Optional.empty()).attributes(EVENT)).isEmpty();
    }

    @Test
    void shouldWriteTenantIdentifiersIntoLegacyPayload() {
        final ObjectNode payload = this.jsonMapper.createObjectNode();

        context(Optional.empty()).enrichLegacyPayload(payload,
                Map.of("tenantId", "7", "userId", "11", "departmentId", "13"));

        assertThat(payload.get("tenantId").get("value").asLong()).isEqualTo(7L);
        assertThat(payload.get("userId").get("value").asLong()).isEqualTo(11L);
        assertThat(payload.get("departmentId").get("value").asLong()).isEqualTo(13L);
    }

    @Test
    void shouldKeepIdentifiersCarriedByEventWhenContextIsMissing() {
        final ObjectNode payload = this.jsonMapper.createObjectNode();
        payload.putObject("tenantId").put("value", 5L);

        context(Optional.empty()).enrichLegacyPayload(payload, Map.of());

        assertThat(payload.get("tenantId").get("value").asLong()).isEqualTo(5L);
        assertThat(payload.get("userId").isNull()).isTrue();
    }

    private TenantIntegrationEventContext context(final Optional<TenantDetails> tenantDetails) {
        final StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("tenantContextProvider", (TenantContextProvider) () -> tenantDetails);
        return new TenantIntegrationEventContext(beanFactory.getBeanProvider(TenantContextProvider.class));
    }
}
