package com.warehouse.deliveryhandover.domain.vo;

public record HandoverRequirements(boolean recipientSignature,
                                   ReceiverPolicy receiverPolicy,
                                   boolean deliveryScan,
                                   boolean skipInvalidShipments,
                                   boolean proofOfDelivery) {
}
