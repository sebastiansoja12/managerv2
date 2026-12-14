package com.warehouse.deliveryhandover.domain.enumeration;

public enum HandoverTokenCheck {
    NOT_REQUIRED,
    CONFIRMED,
    NOT_ISSUED,
    CODE_REQUIRED,
    INVALID,
    EXPIRED,
    LOCKED,
    REFUSED,
    UNAVAILABLE;

    public boolean passed() {
        return this == NOT_REQUIRED || this == CONFIRMED;
    }
}
