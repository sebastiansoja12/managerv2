package com.warehouse.logistics.infrastructure.adapter.secondary.entity;

import java.util.Objects;

import com.warehouse.commonassets.identificator.DepartmentId;
import jakarta.persistence.*;

@Entity(name = "delivery.SupplierEntity")
@Table(name = "supplier")
public class SupplierEntity {

    @Id
    @Column(name = "supplier_code", nullable = false, unique = true)
    private String supplierCode;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "telephone", nullable = false)
    private String telephone;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    public SupplierEntity() {
    }

    public SupplierEntity(final String supplierCode,
                          final String firstName,
                          final String lastName,
                          final String telephone,
                          final Boolean active,
                          final DepartmentId departmentId) {
        this.supplierCode = supplierCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.telephone = telephone;
        this.active = active;
        this.departmentId = departmentId;
    }

    public boolean isActive() {
        return active;
    }

    public static SupplierEntityBuilder builder() {
        return new SupplierEntityBuilder();
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getTelephone() {
        return telephone;
    }

    public Boolean getActive() {
        return active;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    public void setActive(final Boolean active) {
        this.active = active;
    }

    public void setDepartmentId(final DepartmentId departmentId) {
        this.departmentId = departmentId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierEntity other)) {
            return false;
        }
        return Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(telephone, other.telephone)
                && Objects.equals(active, other.active)
                && Objects.equals(departmentId, other.departmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierCode, firstName, lastName, telephone, active, departmentId);
    }

    @Override
    public String toString() {
        return "SupplierEntity(supplierCode=" + supplierCode
                + ", firstName=" + firstName
                + ", lastName=" + lastName
                + ", telephone=" + telephone
                + ", active=" + active
                + ", departmentId=" + departmentId + ")";
    }

    public static class SupplierEntityBuilder {

        private String supplierCode;
        private String firstName;
        private String lastName;
        private String telephone;
        private Boolean active;
        private DepartmentId departmentId;

        SupplierEntityBuilder() {
        }

        public SupplierEntityBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public SupplierEntityBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public SupplierEntityBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public SupplierEntityBuilder telephone(final String telephone) {
            this.telephone = telephone;
            return this;
        }

        public SupplierEntityBuilder active(final Boolean active) {
            this.active = active;
            return this;
        }

        public SupplierEntityBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public SupplierEntity build() {
            return new SupplierEntity(supplierCode, firstName, lastName, telephone, active, departmentId);
        }
    }
}
