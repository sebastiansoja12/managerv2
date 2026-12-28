package com.warehouse.delivery.application.port.primary.command;

public record SearchDeliveriesCommand(int page, int size, DeliveryReadFilter filter, DeliveryReadSort sort) {

    public SearchDeliveriesCommand {
        filter = filter == null ? DeliveryReadFilter.none() : filter;
        sort = sort == null ? DeliveryReadSort.newestFirst() : sort;
    }
}
