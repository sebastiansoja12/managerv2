package com.warehouse.csv.domain.vo;

import java.util.Objects;

public final class ParcelCsv {
    private final Long shipmentId;
    private final String firstName;
    private final String lastName;
    private final String senderEmail;
    private final String senderTelephoneNumber;
    private final String senderCity;
    private final String senderPostalCode;
    private final String senderStreet;
    private final String recipientFirstName;
    private final String recipientLastName;
    private final String recipientEmail;
    private final String recipientTelephoneNumber;
    private final String recipientCity;
    private final String recipientPostalCode;
    private final String recipientStreet;

    ParcelCsv(final Long shipmentId,
              final String firstName,
              final String lastName,
              final String senderEmail,
              final String senderTelephoneNumber,
              final String senderCity,
              final String senderPostalCode,
              final String senderStreet,
              final String recipientFirstName,
              final String recipientLastName,
              final String recipientEmail,
              final String recipientTelephoneNumber,
              final String recipientCity,
              final String recipientPostalCode,
              final String recipientStreet) {
        this.shipmentId = shipmentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.senderEmail = senderEmail;
        this.senderTelephoneNumber = senderTelephoneNumber;
        this.senderCity = senderCity;
        this.senderPostalCode = senderPostalCode;
        this.senderStreet = senderStreet;
        this.recipientFirstName = recipientFirstName;
        this.recipientLastName = recipientLastName;
        this.recipientEmail = recipientEmail;
        this.recipientTelephoneNumber = recipientTelephoneNumber;
        this.recipientCity = recipientCity;
        this.recipientPostalCode = recipientPostalCode;
        this.recipientStreet = recipientStreet;
    }

    public static ParcelCsvBuilder builder() {
        return new ParcelCsvBuilder();
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getSenderTelephoneNumber() {
        return senderTelephoneNumber;
    }

    public String getSenderCity() {
        return senderCity;
    }

    public String getSenderPostalCode() {
        return senderPostalCode;
    }

    public String getSenderStreet() {
        return senderStreet;
    }

    public String getRecipientFirstName() {
        return recipientFirstName;
    }

    public String getRecipientLastName() {
        return recipientLastName;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getRecipientTelephoneNumber() {
        return recipientTelephoneNumber;
    }

    public String getRecipientCity() {
        return recipientCity;
    }

    public String getRecipientPostalCode() {
        return recipientPostalCode;
    }

    public String getRecipientStreet() {
        return recipientStreet;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ParcelCsv other)) {
            return false;
        }
        return Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(senderEmail, other.senderEmail)
                && Objects.equals(senderTelephoneNumber, other.senderTelephoneNumber)
                && Objects.equals(senderCity, other.senderCity)
                && Objects.equals(senderPostalCode, other.senderPostalCode)
                && Objects.equals(senderStreet, other.senderStreet)
                && Objects.equals(recipientFirstName, other.recipientFirstName)
                && Objects.equals(recipientLastName, other.recipientLastName)
                && Objects.equals(recipientEmail, other.recipientEmail)
                && Objects.equals(recipientTelephoneNumber, other.recipientTelephoneNumber)
                && Objects.equals(recipientCity, other.recipientCity)
                && Objects.equals(recipientPostalCode, other.recipientPostalCode)
                && Objects.equals(recipientStreet, other.recipientStreet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipmentId, firstName, lastName, senderEmail, senderTelephoneNumber, senderCity, senderPostalCode, senderStreet, recipientFirstName, recipientLastName, recipientEmail, recipientTelephoneNumber, recipientCity, recipientPostalCode, recipientStreet);
    }

    @Override
    public String toString() {
        return "ParcelCsv(shipmentId=" + shipmentId
                + ", firstName=" + firstName
                + ", lastName=" + lastName
                + ", senderEmail=" + senderEmail
                + ", senderTelephoneNumber=" + senderTelephoneNumber
                + ", senderCity=" + senderCity
                + ", senderPostalCode=" + senderPostalCode
                + ", senderStreet=" + senderStreet
                + ", recipientFirstName=" + recipientFirstName
                + ", recipientLastName=" + recipientLastName
                + ", recipientEmail=" + recipientEmail
                + ", recipientTelephoneNumber=" + recipientTelephoneNumber
                + ", recipientCity=" + recipientCity
                + ", recipientPostalCode=" + recipientPostalCode
                + ", recipientStreet=" + recipientStreet + ")";
    }

    public static class ParcelCsvBuilder {

        private Long shipmentId;
        private String firstName;
        private String lastName;
        private String senderEmail;
        private String senderTelephoneNumber;
        private String senderCity;
        private String senderPostalCode;
        private String senderStreet;
        private String recipientFirstName;
        private String recipientLastName;
        private String recipientEmail;
        private String recipientTelephoneNumber;
        private String recipientCity;
        private String recipientPostalCode;
        private String recipientStreet;

        ParcelCsvBuilder() {
        }

        public ParcelCsvBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ParcelCsvBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public ParcelCsvBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public ParcelCsvBuilder senderEmail(final String senderEmail) {
            this.senderEmail = senderEmail;
            return this;
        }

        public ParcelCsvBuilder senderTelephoneNumber(final String senderTelephoneNumber) {
            this.senderTelephoneNumber = senderTelephoneNumber;
            return this;
        }

        public ParcelCsvBuilder senderCity(final String senderCity) {
            this.senderCity = senderCity;
            return this;
        }

        public ParcelCsvBuilder senderPostalCode(final String senderPostalCode) {
            this.senderPostalCode = senderPostalCode;
            return this;
        }

        public ParcelCsvBuilder senderStreet(final String senderStreet) {
            this.senderStreet = senderStreet;
            return this;
        }

        public ParcelCsvBuilder recipientFirstName(final String recipientFirstName) {
            this.recipientFirstName = recipientFirstName;
            return this;
        }

        public ParcelCsvBuilder recipientLastName(final String recipientLastName) {
            this.recipientLastName = recipientLastName;
            return this;
        }

        public ParcelCsvBuilder recipientEmail(final String recipientEmail) {
            this.recipientEmail = recipientEmail;
            return this;
        }

        public ParcelCsvBuilder recipientTelephoneNumber(final String recipientTelephoneNumber) {
            this.recipientTelephoneNumber = recipientTelephoneNumber;
            return this;
        }

        public ParcelCsvBuilder recipientCity(final String recipientCity) {
            this.recipientCity = recipientCity;
            return this;
        }

        public ParcelCsvBuilder recipientPostalCode(final String recipientPostalCode) {
            this.recipientPostalCode = recipientPostalCode;
            return this;
        }

        public ParcelCsvBuilder recipientStreet(final String recipientStreet) {
            this.recipientStreet = recipientStreet;
            return this;
        }

        public ParcelCsv build() {
            return new ParcelCsv(shipmentId, firstName, lastName, senderEmail, senderTelephoneNumber, senderCity, senderPostalCode, senderStreet, recipientFirstName, recipientLastName, recipientEmail, recipientTelephoneNumber, recipientCity, recipientPostalCode, recipientStreet);
        }
    }
}
