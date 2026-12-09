package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

public record ReturnRequestAcceptedResponse(String status) {

    public static final ReturnRequestAcceptedResponse ACCEPTED = new ReturnRequestAcceptedResponse("ACCEPTED");
}
