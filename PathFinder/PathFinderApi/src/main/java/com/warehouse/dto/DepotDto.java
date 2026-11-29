package com.warehouse.dto;

import java.util.Objects;

public class DepotDto {
	String city;

	String street;

	String country;

	String depotCode;

	public DepotDto() {
	}

	public DepotDto(final String city,
	                final String street,
	                final String country,
	                final String depotCode) {
		this.city = city;
		this.street = street;
		this.country = country;
		this.depotCode = depotCode;
	}

	public String getCity() {
		return city;
	}

	public String getStreet() {
		return street;
	}

	public String getCountry() {
		return country;
	}

	public String getDepotCode() {
		return depotCode;
	}

	public void setCity(final String city) {
		this.city = city;
	}

	public void setStreet(final String street) {
		this.street = street;
	}

	public void setCountry(final String country) {
		this.country = country;
	}

	public void setDepotCode(final String depotCode) {
		this.depotCode = depotCode;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DepotDto other)) {
			return false;
		}
		return Objects.equals(city, other.city)
				&& Objects.equals(street, other.street)
				&& Objects.equals(country, other.country)
				&& Objects.equals(depotCode, other.depotCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(city, street, country, depotCode);
	}

	@Override
	public String toString() {
		return "DepotDto(city=" + city
				+ ", street=" + street
				+ ", country=" + country
				+ ", depotCode=" + depotCode + ")";
	}
}
