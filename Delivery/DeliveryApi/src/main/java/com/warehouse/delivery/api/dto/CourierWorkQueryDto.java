package com.warehouse.delivery.api.dto;

import java.time.LocalDate;

import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;

public record CourierWorkQueryDto(DepartmentId departmentId,
                                  CourierWorkState state,
                                  LocalDate day,
                                  SupplierId supplierId,
                                  int page,
                                  int size) {
}
