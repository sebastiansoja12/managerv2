package com.warehouse.returning.domain.vo;

import java.util.Objects;

public final class Sender {
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String telephoneNumber;
    private final String city;
    private final String postalCode;
    private final String street;

    Sender(final String firstName,
           final String lastName,
           final String email,
           final String telephoneNumber,
           final String city,
           final String postalCode,
           final String street) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.telephoneNumber = telephoneNumber;
        this.city = city;
        this.postalCode = postalCode;
        this.street = street;
    }

    public static SenderBuilder builder() {
        return new SenderBuilder();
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sender other)) {
            return false;
        }
        return Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(email, other.email)
                && Objects.equals(telephoneNumber, other.telephoneNumber)
                && Objects.equals(city, other.city)
                && Objects.equals(postalCode, other.postalCode)
                && Objects.equals(street, other.street);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, email, telephoneNumber, city, postalCode, street);
    }

    @Override
    public String toString() {
        return "Sender(firstName=" + firstName
                + ", lastName=" + lastName
                + ", email=" + email
                + ", telephoneNumber=" + telephoneNumber
                + ", city=" + city
                + ", postalCode=" + postalCode
                + ", street=" + street + ")";
    }

    public static class SenderBuilder {

        private String firstName;
        private String lastName;
        private String email;
        private String telephoneNumber;
        private String city;
        private String postalCode;
        private String street;

        SenderBuilder() {
        }

        public SenderBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public SenderBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public SenderBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public SenderBuilder telephoneNumber(final String telephoneNumber) {
            this.telephoneNumber = telephoneNumber;
            return this;
        }

        public SenderBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public SenderBuilder postalCode(final String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public SenderBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public Sender build() {
            return new Sender(firstName, lastName, email, telephoneNumber, city, postalCode, street);
        }
    }
}
