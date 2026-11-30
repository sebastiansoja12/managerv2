package com.warehouse.organisationstructure.department.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

public final class DepartmentDto {

    private final DepartmentCodeApi departmentCode;

    private final String city;

    private final String street;

    private final String postalCode;

    private final String nip;

    private final String telephoneNumber;

    private final String openingHours;

    private final Boolean active;

    private final String countryCode;

    public DepartmentDto(final DepartmentCodeApi departmentCode,
                         final String city,
                         final String street,
                         final String postalCode,
                         final String nip,
                         final String telephoneNumber,
                         final String openingHours,
                         final Boolean active,
                         final String countryCode) {
        this.departmentCode = departmentCode;
        this.city = city;
        this.street = street;
        this.postalCode = postalCode;
        this.nip = nip;
        this.telephoneNumber = telephoneNumber;
        this.openingHours = openingHours;
        this.active = active;
        this.countryCode = countryCode;
    }

    public DepartmentCodeApi getDepartmentCode() {
        return departmentCode;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getNip() {
        return nip;
    }

    public String getTelephoneNumber() {
        return telephoneNumber;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public Boolean getActive() {
        return active;
    }

    public String getCountryCode() {
        return countryCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DepartmentDto other)) {
            return false;
        }
        return Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(city, other.city)
                && Objects.equals(street, other.street)
                && Objects.equals(postalCode, other.postalCode)
                && Objects.equals(nip, other.nip)
                && Objects.equals(telephoneNumber, other.telephoneNumber)
                && Objects.equals(openingHours, other.openingHours)
                && Objects.equals(active, other.active)
                && Objects.equals(countryCode, other.countryCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentCode, city, street, postalCode, nip, telephoneNumber, openingHours, active, countryCode);
    }

    @Override
    public String toString() {
        return "DepartmentDto(departmentCode=" + departmentCode
                + ", city=" + city
                + ", street=" + street
                + ", postalCode=" + postalCode
                + ", nip=" + nip
                + ", telephoneNumber=" + telephoneNumber
                + ", openingHours=" + openingHours
                + ", active=" + active
                + ", countryCode=" + countryCode + ")";
    }
}
