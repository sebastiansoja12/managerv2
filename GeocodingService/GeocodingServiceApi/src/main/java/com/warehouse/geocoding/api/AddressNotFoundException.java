package com.warehouse.geocoding.api;

public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException(final String message) {
        super(message);
    }
}
