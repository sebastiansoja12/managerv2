package com.warehouse.terminal.domain.model;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;

public class Department {
    private DepartmentId departmentId;
    private DepartmentCode departmentCode;
    private Boolean active;
    private Double latitude;
    private Double longitude;

    public Department(final DepartmentCode departmentCode, final Boolean active) {
        this.departmentCode = departmentCode;
        this.active = active;
    }

    public Department(final DepartmentCode departmentCode, final Double latitude, final Double longitude) {
        this.departmentCode = departmentCode;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Department(final DepartmentId departmentId,
                      final DepartmentCode departmentCode,
                      final Double latitude,
                      final Double longitude) {
        this(departmentCode, latitude, longitude);
        this.departmentId = departmentId;
    }

    public DepartmentId departmentId() {
        return departmentId;
    }

    public DepartmentCode departmentCode() {
        return departmentCode;
    }

    public boolean isActive() {
        return active;
    }

    public Double latitude() {
        return latitude;
    }

    public Double longitude() {
        return longitude;
    }

    public Coordinates coordinates() {
        return new Coordinates(latitude, longitude);
    }

    public class Coordinates {
        private Double latitude;
        private Double longitude;

        public Coordinates(final Double latitude, final Double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public Double latitude() {
            return latitude;
        }

        public Double longitude() {
            return longitude;
        }
    }
}
