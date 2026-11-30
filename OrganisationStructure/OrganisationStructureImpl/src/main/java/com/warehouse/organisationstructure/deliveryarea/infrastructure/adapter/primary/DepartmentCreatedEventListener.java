package com.warehouse.organisationstructure.deliveryarea.infrastructure.adapter.primary;

import com.warehouse.organisationstructure.deliveryarea.application.port.primary.DeliveryAreaPort;
import com.warehouse.organisationstructure.department.domain.event.DepartmentCreated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;

public class DepartmentCreatedEventListener {

    private static final Logger log = LoggerFactory.getLogger(DepartmentCreatedEventListener.class);

    private final DeliveryAreaPort deliveryAreaPort;

    public DepartmentCreatedEventListener(final DeliveryAreaPort deliveryAreaPort) {
        this.deliveryAreaPort = deliveryAreaPort;
    }

    @EventListener
    public void handle(final DepartmentCreated event) {
        try {
            deliveryAreaPort.assignAutomaticallyAfterDepartmentCreated(event.getSnapshot().departmentId());
        } catch (final RuntimeException exception) {
            log.warn("Automatic delivery areas were not assigned after department {} was created: {}",
                    event.getSnapshot().departmentCode().getValue(), exception.getMessage());
        }
    }
}
