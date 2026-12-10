package com.warehouse.process.application.port.secondary;

import com.warehouse.commonassets.identificator.UserId;

public interface UserServicePort {

    String getUsername(UserId userId);
}
