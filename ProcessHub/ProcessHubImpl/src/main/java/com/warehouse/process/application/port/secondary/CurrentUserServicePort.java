package com.warehouse.process.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.UserId;

public interface CurrentUserServicePort {

    UserId getCurrentUserId();

    Optional<UserId> findCurrentSupplierId();
}
