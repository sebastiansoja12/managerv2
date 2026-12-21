package com.warehouse.auth.application.port.secondary;

import com.warehouse.auth.domain.event.UserEvent;

public interface UserEventPublisher {

    void publish(final UserEvent event);
}
