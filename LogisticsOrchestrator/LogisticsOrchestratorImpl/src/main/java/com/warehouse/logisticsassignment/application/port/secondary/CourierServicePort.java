package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsassignment.domain.vo.Courier;

import java.util.List;

public interface CourierServicePort {

    List<Courier> findCouriers(final DepartmentId departmentId);
}
