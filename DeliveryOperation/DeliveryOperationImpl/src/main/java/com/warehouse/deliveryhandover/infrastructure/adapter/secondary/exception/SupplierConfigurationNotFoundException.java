package com.warehouse.deliveryhandover.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProcessException;
import com.warehouse.commonassets.exception.ProcessFailureDetails;

public class SupplierConfigurationNotFoundException extends ProcessException {
	public SupplierConfigurationNotFoundException(final ProcessFailureDetails processFailureDetails) {
		super(processFailureDetails);
	}
}
