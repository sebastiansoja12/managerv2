package com.warehouse.deliveryhandover.domain.vo;

public record HandoverRequirements(boolean recipientSignature,
                                   boolean handoverToken,
                                   boolean deliveryScan,
                                   boolean skipInvalidShipments,
                                   boolean proofOfDelivery) {
}
