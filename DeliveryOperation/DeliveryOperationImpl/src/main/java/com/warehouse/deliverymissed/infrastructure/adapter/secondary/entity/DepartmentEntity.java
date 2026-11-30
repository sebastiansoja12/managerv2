package com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "deliveryMissed.DepartmentEntity")
@Table(name = "department")
public class DepartmentEntity {

    @Id
    @Column(name = "department_code", nullable = false, unique = true)
    private String departmentCode;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "street", nullable = false)
    private String street;

    public DepartmentEntity() {
    }

    public DepartmentEntity(final String departmentCode,
                            final String city,
                            final String street) {
        this.departmentCode = departmentCode;
        this.city = city;
        this.street = street;
    }

    public static DepartmentEntityBuilder builder() {
        return new DepartmentEntityBuilder();
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public void setDepartmentCode(final String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setCity(final String city) {
        this.city = city;
    }

    public void setStreet(final String street) {
        this.street = street;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DepartmentEntity other)) {
            return false;
        }
        return Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(city, other.city)
                && Objects.equals(street, other.street);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentCode, city, street);
    }

    @Override
    public String toString() {
        return "DepartmentEntity(departmentCode=" + departmentCode
                + ", city=" + city
                + ", street=" + street + ")";
    }

    public static class DepartmentEntityBuilder {

        private String departmentCode;
        private String city;
        private String street;

        DepartmentEntityBuilder() {
        }

        public DepartmentEntityBuilder departmentCode(final String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DepartmentEntityBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public DepartmentEntityBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public DepartmentEntity build() {
            return new DepartmentEntity(departmentCode, city, street);
        }
    }
}

