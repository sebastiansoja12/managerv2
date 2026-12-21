package com.warehouse.deliveryhandover.domain.vo;

public record SupplierConfigRequirements(boolean signatureRequired,
                                         boolean deliveryScanRequired,
                                         boolean skipInvalidShipments,
                                         boolean proofOfDeliveryRequired) {
}
