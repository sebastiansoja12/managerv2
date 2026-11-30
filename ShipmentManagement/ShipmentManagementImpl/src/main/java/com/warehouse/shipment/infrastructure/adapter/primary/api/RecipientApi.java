package com.warehouse.shipment.infrastructure.adapter.primary.api;

public class RecipientApi {
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String telephoneNumber;
    private final String city;
    private final String postalCode;
    private final String street;

	public RecipientApi(final String firstName, final String lastName, final String email, final String telephoneNumber,
                        final String city, final String postalCode, final String street) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.telephoneNumber = telephoneNumber;
        this.city = city;
        this.postalCode = postalCode;
        this.street = street;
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

    public static RecipientApiBuilder builder() {
        return new RecipientApiBuilder();
    }

    public static class RecipientApiBuilder {

        private String firstName;
        private String lastName;
        private String email;
        private String telephoneNumber;
        private String city;
        private String postalCode;
        private String street;

        RecipientApiBuilder() {
        }

        public RecipientApiBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public RecipientApiBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public RecipientApiBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public RecipientApiBuilder telephoneNumber(final String telephoneNumber) {
            this.telephoneNumber = telephoneNumber;
            return this;
        }

        public RecipientApiBuilder city(final String city) {
            this.city = city;
            return this;
        }

        public RecipientApiBuilder postalCode(final String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public RecipientApiBuilder street(final String street) {
            this.street = street;
            return this;
        }

        public RecipientApi build() {
            return new RecipientApi(firstName, lastName, email, telephoneNumber, city, postalCode, street);
        }
    }
}
