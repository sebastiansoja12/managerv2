package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.ShipmentId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.shipment.application.port.primary.ShipmentReadModelSyncPort;

@RestController
@RequestMapping("/internal/shipments/read-sync")
class ShipmentReadSyncController {

    private final ShipmentReadModelSyncPort syncPort;

    private final TenantContext operatorContext;

    ShipmentReadSyncController(final ShipmentReadModelSyncPort syncPort,
                               final TenantContext operatorContext) {
        this.syncPort = syncPort;
        this.operatorContext = operatorContext;
    }

    @PostMapping("/{operatorId}/{shipmentId}")
    ResponseEntity<?> syncReadModelForShipment(@PathVariable final Long operatorId, @PathVariable final Long shipmentId) {
        operatorContext.runAs(TenantId.of(operatorId), () -> {
            syncPort.syncReadModel(new ShipmentId(shipmentId));
        });
        return ResponseEntity.ok().build();
    }
}
