package com.warehouse.logisticsassignment.application.port.primary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CourierWorkPort {

    List<CourierWorkSummary> summarize(final DepartmentId departmentId);

    DeliveryReadPage search(final SearchCourierWorkCommand command);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);

    List<DeliveryId> reassign(final ReassignCourierWorkCommand command);
}
