package com.warehouse.returntoken.application.event;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

public interface ReturnTokenIntegrationEvent extends IntegrationEvent, IntegrationEventKey {

    ShipmentId shipmentId();

    DepartmentId departmentId();

    OperatorId operatorId();

    @Override
    default String eventKey() {
        return String.valueOf(shipmentId().value());
    }
}
