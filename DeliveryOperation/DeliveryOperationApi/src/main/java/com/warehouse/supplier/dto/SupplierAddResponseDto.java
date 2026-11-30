package com.warehouse.supplier.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = SupplierAddResponseDto.SupplierAddResponseDtoBuilder.class)
public final class SupplierAddResponseDto {

    private final String firstName;

    private final String lastName;

    private final String telephone;

    private final String supplierCode;

    private final String departmentCode;

    SupplierAddResponseDto(final String firstName,
                           final String lastName,
                           final String telephone,
                           final String supplierCode,
                           final String departmentCode) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.telephone = telephone;
        this.supplierCode = supplierCode;
        this.departmentCode = departmentCode;
    }

    public static SupplierAddResponseDtoBuilder builder() {
        return new SupplierAddResponseDtoBuilder();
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierAddResponseDto other)) {
            return false;
        }
        return Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(telephone, other.telephone)
                && Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(departmentCode, other.departmentCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, telephone, supplierCode, departmentCode);
    }

    @Override
    public String toString() {
        return "SupplierAddResponseDto(firstName=" + firstName
                + ", lastName=" + lastName
                + ", telephone=" + telephone
                + ", supplierCode=" + supplierCode
                + ", departmentCode=" + departmentCode + ")";
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class SupplierAddResponseDtoBuilder {

        private String firstName;
        private String lastName;
        private String telephone;
        private String supplierCode;
        private String departmentCode;

        SupplierAddResponseDtoBuilder() {
        }

        public SupplierAddResponseDtoBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public SupplierAddResponseDtoBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public SupplierAddResponseDtoBuilder telephone(final String telephone) {
            this.telephone = telephone;
            return this;
        }

        public SupplierAddResponseDtoBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public SupplierAddResponseDtoBuilder departmentCode(final String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public SupplierAddResponseDto build() {
            return new SupplierAddResponseDto(firstName, lastName, telephone, supplierCode, departmentCode);
        }
    }
}
