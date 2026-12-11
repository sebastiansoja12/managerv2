package com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto;

public record ReturnLabelDto(LabelPartyDto sender, LabelPartyDto recipient, String barcodeValue) {
}
