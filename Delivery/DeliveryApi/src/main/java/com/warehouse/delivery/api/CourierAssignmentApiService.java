package com.warehouse.delivery.api;

import java.util.List;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.AwaitingCourierQueryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;

public interface CourierAssignmentApiService {

    List<AwaitingCourierDeliveryDto> findAwaitingCourier(final AwaitingCourierQueryDto query);

    void assignAwaitingCourier(final CourierAssignmentDto assignment);

    long countActiveDeliveries(final SupplierId supplierId);
}
