package com.warehouse.supplier.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = SupplierDto.SupplierDtoBuilder.class)
public final class SupplierDto {

    private final String supplierCode;

    private final String firstName;

    private final String lastName;

    private final String telephone;

    private final String departmentCode;

    private final Boolean active;

    SupplierDto(final String supplierCode,
                final String firstName,
                final String lastName,
                final String telephone,
                final String departmentCode,
                final Boolean active) {
        this.supplierCode = supplierCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.telephone = telephone;
        this.departmentCode = departmentCode;
        this.active = active;
    }

    public static SupplierDtoBuilder builder() {
        return new SupplierDtoBuilder();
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

    public String getDepartmentCode() {
        return departmentCode;
    }

    public Boolean getActive() {
        return active;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierDto other)) {
            return false;
        }
        return Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(telephone, other.telephone)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(active, other.active);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierCode, firstName, lastName, telephone, departmentCode, active);
    }

    @Override
    public String toString() {
        return "SupplierDto(supplierCode=" + supplierCode
                + ", firstName=" + firstName
                + ", lastName=" + lastName
                + ", telephone=" + telephone
                + ", departmentCode=" + departmentCode
                + ", active=" + active + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class SupplierDtoBuilder {

        private String supplierCode;
        private String firstName;
        private String lastName;
        private String telephone;
        private String departmentCode;
        private Boolean active;

        SupplierDtoBuilder() {
        }

        public SupplierDtoBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public SupplierDtoBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public SupplierDtoBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public SupplierDtoBuilder telephone(final String telephone) {
            this.telephone = telephone;
            return this;
        }

        public SupplierDtoBuilder departmentCode(final String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public SupplierDtoBuilder active(final Boolean active) {
            this.active = active;
            return this;
        }

        public SupplierDto build() {
            return new SupplierDto(supplierCode, firstName, lastName, telephone, departmentCode, active);
        }
    }
}
