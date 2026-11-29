package com.warehouse.deliveryreject.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreject.domain.port.secondary.PersonShipmentServicePort;
import com.warehouse.deliveryreject.domain.vo.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PersonShipmentServiceAdapter implements PersonShipmentServicePort {
    private static final Logger log = LoggerFactory.getLogger(PersonShipmentServiceAdapter.class);

    @Override
    public Person getRecipient(final ShipmentId shipmentId) {
        return null;
    }
}
