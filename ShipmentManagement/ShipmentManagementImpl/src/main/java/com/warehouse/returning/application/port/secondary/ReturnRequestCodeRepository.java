package com.warehouse.returning.application.port.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returning.domain.model.ReturnRequestCode;

public interface ReturnRequestCodeRepository {

    void save(final ReturnRequestCode returnRequestCode);

    Optional<ReturnRequestCode> findActive(final ShipmentId shipmentId, final Instant now);

    long countIssuedSince(final ShipmentId shipmentId, final Instant since);

    void deleteExpiredBefore(final Instant expiredBefore);
}
