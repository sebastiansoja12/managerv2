package com.warehouse.auth.domain.port.secondary;

import com.warehouse.auth.domain.event.UserEvent;

public interface UserEventPublisher {

    void publish(final UserEvent event);
}
