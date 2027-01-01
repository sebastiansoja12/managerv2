package com.warehouse.delivery.application.port.primary;

import java.time.LocalDate;
import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.command.TransferToCourierCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.domain.vo.CourierWorkSummary;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public interface CourierWorkPort {

    List<CourierWorkSummary> findCourierWorkSummaries(final DepartmentId departmentId, final LocalDate day);

    DeliveryReadPage findCourierWork(final SearchCourierWorkCommand command);

    List<DeliverySnapshot> findDeliveries(final List<DeliveryId> deliveryIds);

    void transferToCourier(final TransferToCourierCommand command);
}
