package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceSellerServicePort;
import com.warehouse.billing.invoice.domain.vo.InvoiceParty;
import com.warehouse.billing.invoice.domain.vo.InvoiceSeller;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantConfigurationDto;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentPaymentConfigurationDto;

import java.util.Optional;
import java.util.function.Function;

public class InvoiceSellerServiceAdapter implements InvoiceSellerServicePort {

    private final TenantApiService tenantApiService;

    private final TenantContextProvider tenantContextProvider;

    public InvoiceSellerServiceAdapter(final TenantApiService tenantApiService,
                                       final TenantContextProvider tenantContextProvider) {
        this.tenantApiService = tenantApiService;
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public InvoiceSeller currentSeller() {
        final TenantDto tenant = this.tenantApiService.getById(this.tenantContextProvider.currentTenantId());
        final Optional<ShipmentPaymentConfigurationDto> billing = Optional.ofNullable(tenant.configuration())
                .map(TenantConfigurationDto::shipmentConfiguration)
                .map(ShipmentConfigurationDto::paymentConfiguration);
        return new InvoiceSeller(new InvoiceParty(tenant.companyName(), tenant.taxId(),
                billing(billing, ShipmentPaymentConfigurationDto::billingStreet),
                billing(billing, ShipmentPaymentConfigurationDto::billingPostalCode),
                billing(billing, ShipmentPaymentConfigurationDto::billingCity),
                billing(billing, ShipmentPaymentConfigurationDto::billingCountryCode),
                tenant.contactEmail()),
                billing(billing, ShipmentPaymentConfigurationDto::bankAccount));
    }

    private String billing(final Optional<ShipmentPaymentConfigurationDto> billing,
                           final Function<ShipmentPaymentConfigurationDto, String> field) {
        return billing.map(field).orElse(null);
    }
}
