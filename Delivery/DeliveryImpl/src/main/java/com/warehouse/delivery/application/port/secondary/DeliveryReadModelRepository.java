package com.warehouse.delivery.application.port.secondary;

import java.util.List;

import com.warehouse.delivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;

public interface DeliveryReadModelRepository {

    void sync(final DeliveryReadModelSnapshot delivery);

    DeliveryReadPage search(final SearchDeliveriesCommand command);

    List<DeliveryReadItem> findCourierWork(final CourierWorkFilter filter);

    DeliveryReadPage searchCourierWork(final SearchCourierWorkCommand command);
}
