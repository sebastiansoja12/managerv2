package com.warehouse.shipment.domain.service;

import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentLimits;
import com.warehouse.shipment.domain.vo.conf.ShipmentMetrics;

public class ShipmentStateValidatorServiceImpl implements ShipmentStateValidatorService {
	@Override
	public Result<Void, String> validateShipmentLimitations(final TenantShipmentConfiguration shipmentConfiguration,
															final ShipmentMetrics shipmentMetrics) {
		final ShipmentLimits shipmentLimits = shipmentConfiguration.limits();

		if (!shipmentLimits.allowOversized()) {
            return shipmentMetrics.validateBasedOnLimits(shipmentLimits);
		}

		return Result.success();
	}
}
