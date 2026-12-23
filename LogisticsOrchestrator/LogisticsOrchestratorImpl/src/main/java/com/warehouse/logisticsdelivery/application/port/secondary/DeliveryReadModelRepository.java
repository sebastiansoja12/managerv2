package com.warehouse.logisticsdelivery.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;

import java.util.List;

public interface DeliveryReadModelRepository {

    void sync(final DeliveryReadModelSnapshot delivery);

    DeliveryReadPage search(final SearchDeliveriesCommand command);

    List<DeliveryReadItem> findCourierWork(final CourierWorkFilter filter);

    DeliveryReadPage searchCourierWork(final CourierWorkFilter filter, final SupplierId supplierId, final int page,
                                       final int size);
}
