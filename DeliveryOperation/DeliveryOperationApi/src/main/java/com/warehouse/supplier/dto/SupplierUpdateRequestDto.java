package com.warehouse.supplier.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = SupplierUpdateRequestDto.SupplierUpdateRequestDtoBuilder.class)
public final class SupplierUpdateRequestDto {

    private final String firstName;

    private final String lastName;

    private final String telephone;

    private final String supplierCode;

    private final String departmentCode;

    private final Boolean active;

    SupplierUpdateRequestDto(final String firstName,
                             final String lastName,
                             final String telephone,
                             final String supplierCode,
                             final String departmentCode,
                             final Boolean active) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.telephone = telephone;
        this.supplierCode = supplierCode;
        this.departmentCode = departmentCode;
        this.active = active;
    }

    public static SupplierUpdateRequestDtoBuilder builder() {
        return new SupplierUpdateRequestDtoBuilder();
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

    public String getSupplierCode() {
        return supplierCode;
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
        if (!(o instanceof SupplierUpdateRequestDto other)) {
            return false;
        }
        return Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(telephone, other.telephone)
                && Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(active, other.active);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, telephone, supplierCode, departmentCode, active);
    }

    @Override
    public String toString() {
        return "SupplierUpdateRequestDto(firstName=" + firstName
                + ", lastName=" + lastName
                + ", telephone=" + telephone
                + ", supplierCode=" + supplierCode
                + ", departmentCode=" + departmentCode
                + ", active=" + active + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class SupplierUpdateRequestDtoBuilder {

        private String firstName;
        private String lastName;
        private String telephone;
        private String supplierCode;
        private String departmentCode;
        private Boolean active;

        SupplierUpdateRequestDtoBuilder() {
        }

        public SupplierUpdateRequestDtoBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public SupplierUpdateRequestDtoBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public SupplierUpdateRequestDtoBuilder telephone(final String telephone) {
            this.telephone = telephone;
            return this;
        }

        public SupplierUpdateRequestDtoBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public SupplierUpdateRequestDtoBuilder departmentCode(final String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public SupplierUpdateRequestDtoBuilder active(final Boolean active) {
            this.active = active;
            return this;
        }

        public SupplierUpdateRequestDto build() {
            return new SupplierUpdateRequestDto(firstName, lastName, telephone, supplierCode, departmentCode, active);
        }
    }
}
