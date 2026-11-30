package com.warehouse.logisticsdelivery.application.port.secondary;

import com.warehouse.logisticsdelivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;

public interface DeliveryReadModelRepository {

    void sync(final DeliveryReadModelSnapshot delivery);

    DeliveryReadPage search(final SearchDeliveriesCommand command);
}
