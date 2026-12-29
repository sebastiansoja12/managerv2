package com.warehouse.delivery.application.port.primary;

import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;

import java.time.LocalDate;

public interface DeliveryReadModelPort {

    void sync(final DeliveryReadModelSnapshot delivery);

    int syncReadModels(final LocalDate dateFrom, final LocalDate dateTo);

    DeliveryReadPage search(final SearchDeliveriesCommand command);
}
