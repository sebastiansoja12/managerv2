package com.warehouse.returning;

import com.warehouse.returning.configuration.ShipmentProperties;
import com.warehouse.returning.configuration.TenantMdcFilter;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import com.warehouse.returning.infrastructure.adapter.primary.security.JwtProvider;
import com.warehouse.returning.infrastructure.adapter.primary.security.ApiKeyService;

@TestConfiguration
public class ReturningTestConfiguration {

    @Bean
    public TenantMdcFilter tenantMdcFilter() {
        return Mockito.mock(TenantMdcFilter.class);
    }

    @Bean
    public ApiKeyService apiKeyService() {
        return Mockito.mock(ApiKeyService.class);
    }

    @Bean
    public JwtProvider jwtProvider() {
        return Mockito.mock(JwtProvider.class);
    }

    @Bean
    public ShipmentProperties shipmentProperties() {
        return Mockito.mock(ShipmentProperties.class);
    }
}
