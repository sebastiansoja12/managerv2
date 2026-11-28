package com.warehouse.returning.domain.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.warehouse.returning.domain.event.ReturnPackageChanged;
import com.warehouse.returning.domain.port.secondary.ShipmentNotifyClientPort;
import com.warehouse.returning.domain.service.ReturnService;
import com.warehouse.returning.domain.vo.ReturnPackageSnapshot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ReturnPackageEventListener {

    private static final Logger log = LoggerFactory.getLogger(ReturnPackageEventListener.class);

    private final ReturnService returnService;

    private final ShipmentNotifyClientPort shipmentNotifyClientPort;

    private final String messageLog = "Shipment %s updated successfully";

    public ReturnPackageEventListener(final ReturnService returnService,
                                      final ShipmentNotifyClientPort shipmentNotifyClientPort) {
        this.returnService = returnService;
        this.shipmentNotifyClientPort = shipmentNotifyClientPort;
    }

    @EventListener
    public void handle(final ReturnPackageChanged event) {
        final ReturnPackageSnapshot snapshot = event.getSnapshot();
    }
}
