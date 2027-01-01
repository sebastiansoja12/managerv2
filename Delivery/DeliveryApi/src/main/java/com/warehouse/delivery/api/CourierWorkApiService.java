package com.warehouse.delivery.api;

import java.time.LocalDate;
import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.dto.CourierTransferDto;
import com.warehouse.delivery.api.dto.CourierWorkPageDto;
import com.warehouse.delivery.api.dto.CourierWorkQueryDto;
import com.warehouse.delivery.api.dto.CourierWorkSummaryDto;
import com.warehouse.delivery.api.dto.DeliveryDto;

public interface CourierWorkApiService {

    List<CourierWorkSummaryDto> findCourierWorkSummaries(final DepartmentId departmentId, final LocalDate day);

    CourierWorkPageDto findCourierWork(final CourierWorkQueryDto query);

    List<DeliveryDto> findDeliveries(final List<DeliveryId> deliveryIds);

    void transferToCourier(final CourierTransferDto transfer);
}
