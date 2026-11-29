package com.warehouse.supplier.dto;

import java.util.Objects;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = SupplierAddRequestDto.SupplierAddRequestDtoBuilder.class)
public final class SupplierAddRequestDto {

	private final String firstName;

	private final String lastName;

	private final String telephone;

	private final String departmentCode;

	private final String supplierCode;

	SupplierAddRequestDto(final String firstName,
	                      final String lastName,
	                      final String telephone,
	                      final String departmentCode,
	                      final String supplierCode) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.telephone = telephone;
		this.departmentCode = departmentCode;
		this.supplierCode = supplierCode;
	}

	public static SupplierAddRequestDtoBuilder builder() {
		return new SupplierAddRequestDtoBuilder();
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

	public String getSupplierCode() {
		return supplierCode;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof SupplierAddRequestDto other)) {
			return false;
		}
		return Objects.equals(firstName, other.firstName)
				&& Objects.equals(lastName, other.lastName)
				&& Objects.equals(telephone, other.telephone)
				&& Objects.equals(departmentCode, other.departmentCode)
				&& Objects.equals(supplierCode, other.supplierCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(firstName, lastName, telephone, departmentCode, supplierCode);
	}

	@Override
	public String toString() {
		return "SupplierAddRequestDto(firstName=" + firstName
				+ ", lastName=" + lastName
				+ ", telephone=" + telephone
				+ ", departmentCode=" + departmentCode
				+ ", supplierCode=" + supplierCode + ")";
	}

	@JsonPOJOBuilder(withPrefix = "")
	public static class SupplierAddRequestDtoBuilder {

		private String firstName;
		private String lastName;
		private String telephone;
		private String departmentCode;
		private String supplierCode;

		SupplierAddRequestDtoBuilder() {
		}

		public SupplierAddRequestDtoBuilder firstName(final String firstName) {
			this.firstName = firstName;
			return this;
		}

		public SupplierAddRequestDtoBuilder lastName(final String lastName) {
			this.lastName = lastName;
			return this;
		}

		public SupplierAddRequestDtoBuilder telephone(final String telephone) {
			this.telephone = telephone;
			return this;
		}

		public SupplierAddRequestDtoBuilder departmentCode(final String departmentCode) {
			this.departmentCode = departmentCode;
			return this;
		}

		public SupplierAddRequestDtoBuilder supplierCode(final String supplierCode) {
			this.supplierCode = supplierCode;
			return this;
		}

		public SupplierAddRequestDto build() {
			return new SupplierAddRequestDto(firstName, lastName, telephone, departmentCode, supplierCode);
		}
	}
}