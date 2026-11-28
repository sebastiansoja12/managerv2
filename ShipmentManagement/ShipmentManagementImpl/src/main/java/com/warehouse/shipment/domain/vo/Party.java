package com.warehouse.shipment.domain.vo;

import com.warehouse.commonassets.enumeration.CountryCode;

public class Party {

    private final String firstName;
    private final String lastName;
    private final String email;
    private final String telephoneNumber;
    private final String city;
    private final String postalCode;
    private final String street;
    private final CountryCode countryCode;

    public Party(final String firstName,
                 final String lastName,
                 final String email,
                 final String telephoneNumber,
                 final String city,
                 final String postalCode,
                 final String street,
                 final CountryCode countryCode) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.telephoneNumber = telephoneNumber;
        this.city = city;
        this.postalCode = postalCode;
        this.street = street;
        this.countryCode = countryCode;
    }

    public Party withCountryCode(final CountryCode countryCode) {
        return new Party(firstName, lastName, email, telephoneNumber, city, postalCode, street, countryCode);
    }

    public Address getAddress() {
        return new Address(city, street, postalCode, countryCode);
    }

    public CountryCode getCountryCode() {
        return countryCode;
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

    public String getPostalCode() {
        return postalCode;
    }

    public String getStreet() {
        return street;
    }

    public static PartyBuilder builder() {
        return new PartyBuilder();
    }

    public static class PartyBuilder {

        private String firstName;
        private String lastName;
        private String email;
        private String telephoneNumber;
        private String city;
        private String postalCode;
        private String street;
        private CountryCode countryCode;

        PartyBuilder() {
        }

        public PartyBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public PartyBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public PartyBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public PartyBuilder telephoneNumber(final String telephoneNumber) {
            this.telephoneNumber = telephoneNumber;
            return this;
        }

        public PartyBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public PartyBuilder postalCode(final String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public PartyBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public PartyBuilder countryCode(final CountryCode countryCode) {
            this.countryCode = countryCode;
            return this;
        }

        public Party build() {
            return new Party(firstName, lastName, email, telephoneNumber, city, postalCode, street, countryCode);
        }
    }
}
