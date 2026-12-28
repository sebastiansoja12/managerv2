package com.warehouse.delivery.application.listener;

import java.util.List;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.application.port.secondary.CourierServicePort;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryReadModelRebuilt;
import com.warehouse.delivery.domain.vo.AssignedCourier;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.shipment.api.event.ShipmentDeliveryReadModelChanged;
import com.warehouse.shipment.api.event.snapshot.ShipmentDeliveryReadModelData;
import org.springframework.stereotype.Component;

@Component
public class ShipmentDeliveryDetailsTranslator {

    private final CourierServicePort courierServicePort;

    public ShipmentDeliveryDetailsTranslator(final CourierServicePort courierServicePort) {
        this.courierServicePort = courierServicePort;
    }

    @IntegrationEventTranslation
    public List<ShipmentDeliveryReadModelChanged> translate(final DeliveryChanged event) {
        return shipmentDeliveryDetails(event.getSnapshot());
    }

    @IntegrationEventTranslation
    public List<ShipmentDeliveryReadModelChanged> translate(final DeliveryReadModelRebuilt event) {
        return shipmentDeliveryDetails(event.getSnapshot());
    }

    private List<ShipmentDeliveryReadModelChanged> shipmentDeliveryDetails(final DeliverySnapshot delivery) {
        return delivery.target().shipmentId()
                .filter(shipmentId -> delivery.status() != DeliveryStatus.CANCELED)
                .map(shipmentId -> new ShipmentDeliveryReadModelChanged(details(shipmentId, delivery)))
                .stream()
                .toList();
    }

    private ShipmentDeliveryReadModelData details(final ShipmentId shipmentId, final DeliverySnapshot delivery) {
        final Optional<AssignedCourier> courier = delivery.carrier() == null ? Optional.empty()
                : this.courierServicePort.findCourier(delivery.carrier().supplierId());
        return new ShipmentDeliveryReadModelData(shipmentId, delivery.origin().departmentId(),
                delivery.destination().departmentId(), delivery.currentDepartmentId(),
                delivery.conditions().plannedAt(), delivery.closedAt(),
                courier.map(AssignedCourier::courierCode).orElse(null),
                courier.map(AssignedCourier::name).orElse(null));
    }
}
