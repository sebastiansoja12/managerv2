package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsdelivery.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.domain.vo.CourierWorkSummary;

import java.util.List;

public interface CourierWorkPort {

    List<CourierWorkSummary> summarize(final DepartmentId departmentId);

    DeliveryReadPage search(final SearchCourierWorkCommand command);

    List<DeliveryId> reassign(final ReassignCourierWorkCommand command);
}
