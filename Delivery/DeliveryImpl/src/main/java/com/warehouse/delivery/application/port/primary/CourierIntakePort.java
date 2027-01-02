package com.warehouse.delivery.application.port.primary;

import com.warehouse.delivery.application.port.primary.command.SearchCourierIntakesCommand;
import com.warehouse.delivery.application.port.primary.result.CourierIntakePage;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public interface CourierIntakePort {

    void recordIntakes(final DeliverySnapshot delivery);

    CourierIntakePage search(final SearchCourierIntakesCommand command);
}
