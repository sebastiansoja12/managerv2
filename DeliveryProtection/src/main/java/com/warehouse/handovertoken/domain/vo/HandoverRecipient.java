package com.warehouse.handovertoken.domain.vo;

public record HandoverRecipient(String email, String firstName, String countryCode) {

    @Override
    public String toString() {
        return "HandoverRecipient[countryCode=" + countryCode + "]";
    }
}
