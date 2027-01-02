package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsassignment.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;

import java.time.LocalDate;
import java.util.List;

public interface CourierWorkServicePort {

    List<CourierWorkSummary> summarize(final DepartmentId departmentId, final LocalDate day);

    DeliveryReadPage search(final CourierWorkFilter filter, final SupplierId supplierId, final int page,
                            final int size);

    List<DeliveryId> reassign(final ReassignCourierWorkCommand command);
}
