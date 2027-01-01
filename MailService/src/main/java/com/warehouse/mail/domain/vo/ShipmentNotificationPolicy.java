package com.warehouse.mail.domain.vo;

public record ShipmentNotificationPolicy(boolean notifyRecipientOnCreated,
                                         boolean notifyRecipientOnOutForDelivery,
                                         boolean notifyRecipientOnDelivered,
                                         boolean notifySenderOnException) {

    public static ShipmentNotificationPolicy unrestricted() {
        return new ShipmentNotificationPolicy(true, true, true, true);
    }
}
