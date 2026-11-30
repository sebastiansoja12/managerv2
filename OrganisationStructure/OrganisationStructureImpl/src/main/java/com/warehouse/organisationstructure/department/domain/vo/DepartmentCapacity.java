package com.warehouse.organisationstructure.department.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentId;

public record DepartmentCapacity(DepartmentId departmentId, boolean active, Double latitude, Double longitude,
                                 int dailyCapacity, boolean redirectOverflowToNeighbour) {

    public boolean hasLocation() {
        return latitude != null && longitude != null;
    }
}
