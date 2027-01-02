package com.warehouse.logisticsassignment.infrastructure.adapter.primary.validator;

import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.CourierWorkReassignApiRequest;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DeliveryIdDto;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.SupplierIdDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

public class CourierWorkRequestValidator {

    private static final int MAX_DELIVERIES = 100;

    public void validatePage(final int page, final int size) {
        if (page < 0 || size < 1 || size > MAX_DELIVERIES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid delivery page");
        }
    }

    public void validate(final CourierWorkReassignApiRequest request) {
        final List<DeliveryIdDto> deliveryIds = request.deliveryIds();
        if (deliveryIds == null || deliveryIds.isEmpty() || deliveryIds.size() > MAX_DELIVERIES
                || deliveryIds.stream().anyMatch(deliveryId -> deliveryId == null || deliveryId.value() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Between 1 and 100 deliveries are required");
        }
        if (isWithoutValue(request.currentSupplierId()) || isWithoutValue(request.nextSupplierId())
                || request.nextVehicleId() != null && request.nextVehicleId().value() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supplier and vehicle ids require a value");
        }
    }

    private boolean isWithoutValue(final SupplierIdDto supplierId) {
        return supplierId != null && supplierId.value() == null;
    }
}
