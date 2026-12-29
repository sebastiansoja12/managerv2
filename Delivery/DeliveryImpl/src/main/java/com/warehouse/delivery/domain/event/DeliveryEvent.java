package com.warehouse.delivery.domain.event;

import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public interface DeliveryEvent extends DomainEvent {

    DeliverySnapshot getSnapshot();
}
