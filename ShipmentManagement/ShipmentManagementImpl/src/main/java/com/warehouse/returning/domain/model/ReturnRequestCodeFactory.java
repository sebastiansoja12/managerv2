package com.warehouse.returning.domain.model;

import java.time.Clock;
import java.time.Instant;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.returning.domain.service.ReturnRequestCodeValueGenerator;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

public class ReturnRequestCodeFactory {

    private final Clock clock;
    private final ReturnRequestCodePolicy policy;
    private final ReturnRequestCodeValueGenerator valueGenerator;

    public ReturnRequestCodeFactory(final Clock clock,
                                    final ReturnRequestCodePolicy policy,
                                    final ReturnRequestCodeValueGenerator valueGenerator) {
        this.clock = clock;
        this.policy = policy;
        this.valueGenerator = valueGenerator;
    }

    public ReturnRequestCode issue(final ReturnRequestShipment shipment, final OperatorId operatorId) {
        final Instant now = clock.instant();
        return ReturnRequestCode.issue(shipment.shipmentId(), operatorId, valueGenerator.generate(),
                shipment.recipientEmail(), now, now.plus(policy.validity()));
    }
}
