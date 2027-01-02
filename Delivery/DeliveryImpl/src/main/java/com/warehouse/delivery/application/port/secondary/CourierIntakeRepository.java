package com.warehouse.delivery.application.port.secondary;

import com.warehouse.delivery.application.port.primary.command.SearchCourierIntakesCommand;
import com.warehouse.delivery.application.port.primary.result.CourierIntakePage;
import com.warehouse.delivery.domain.vo.CourierIntake;

public interface CourierIntakeRepository {

    void createOrUpdate(final CourierIntake intake);

    CourierIntakePage search(final SearchCourierIntakesCommand command);
}
