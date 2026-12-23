package com.warehouse.commonassets.logging;

import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

import ch.qos.logback.classic.spi.LoggingEvent;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityContextLogConverterTest {

    private final TenantLogConverter tenantConverter = new TenantLogConverter();

    private final UserLogConverter userConverter = new UserLogConverter();

    private final TenantContext tenantContext = new TenantContext();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldResolveTenantFromRunAs() {
        final LoggingEvent event = event(Map.of("tenant", "5", "user", "50"));

        final String tenant = tenantContext.runAs(new TenantId(1L), () -> tenantConverter.convert(event));
        final String user = tenantContext.runAs(new TenantId(1L), () -> userConverter.convert(event));

        assertThat(tenant).isEqualTo("1");
        assertThat(user).isEqualTo("N/A");
    }

    @Test
    void shouldResolveUserFromRunAs() {
        final String user = tenantContext.runAs(new TenantId(1L), new UserId(10L),
                () -> userConverter.convert(event(Collections.emptyMap())));

        assertThat(user).isEqualTo("10");
    }

    @Test
    void shouldFallBackToMdcWithoutAuthentication() {
        assertThat(tenantConverter.convert(event(Map.of("tenant", "PLATFORM")))).isEqualTo("PLATFORM");
        assertThat(userConverter.convert(event(Collections.emptyMap()))).isEqualTo("N/A");
    }

    private static LoggingEvent event(final Map<String, String> mdc) {
        final LoggingEvent event = new LoggingEvent();
        event.setMDCPropertyMap(mdc);
        return event;
    }
}
