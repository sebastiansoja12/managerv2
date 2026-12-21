package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

public record ReturnTokenLookupRequestDto(String token, String deviceId) {

    @Override
    public String toString() {
        return "ReturnTokenLookupRequestDto[token=******, deviceId=" + deviceId + "]";
    }
}
