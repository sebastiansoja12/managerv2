package com.warehouse.shipment.application.port.secondary;

import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;

public interface ShipmentConfigurationPort {

    TenantShipmentConfiguration getCurrentTenantShipmentConfiguration();
}
