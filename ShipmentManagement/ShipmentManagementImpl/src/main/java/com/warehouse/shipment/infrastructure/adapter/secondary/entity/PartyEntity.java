package com.warehouse.shipment.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.CountryCode;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class PartyEntity {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String telephoneNumber;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String postalCode;

    @Enumerated(EnumType.STRING)
    private CountryCode countryCode;

    public PartyEntity() {
    }

    public PartyEntity(final String firstName,
                       final String lastName,
                       final String email,
                       final String telephoneNumber,
                       final String city,
                       final String street,
                       final String postalCode,
                       final CountryCode countryCode) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.telephoneNumber = telephoneNumber;
        this.city = city;
        this.street = street;
        this.postalCode = postalCode;
        this.countryCode = countryCode;
    }

    public static PartyEntityBuilder builder() {
        return new PartyEntityBuilder();
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephoneNumber() {
        return telephoneNumber;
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

    public CountryCode getCountryCode() {
        return countryCode;
    }

    public static class PartyEntityBuilder {

        private String firstName;
        private String lastName;
        private String email;
        private String telephoneNumber;
        private String city;
        private String street;
        private String postalCode;
        private CountryCode countryCode;

        PartyEntityBuilder() {
        }

        public PartyEntityBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public PartyEntityBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public PartyEntityBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public PartyEntityBuilder telephoneNumber(final String telephoneNumber) {
            this.telephoneNumber = telephoneNumber;
            return this;
        }

        public PartyEntityBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public PartyEntityBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public PartyEntityBuilder postalCode(final String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public PartyEntityBuilder countryCode(final CountryCode countryCode) {
            this.countryCode = countryCode;
            return this;
        }

        public PartyEntity build() {
            return new PartyEntity(firstName, lastName, email, telephoneNumber, city, street, postalCode, countryCode);
        }
    }
}
