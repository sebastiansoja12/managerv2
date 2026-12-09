package com.warehouse.returning.application.service;

import java.time.Clock;
import java.time.Instant;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.domain.event.ReturnRequestCodeIssued;
import com.warehouse.returning.domain.exception.ReturnRequestCodeRequestsExceededException;
import com.warehouse.returning.domain.model.ReturnRequestCode;
import com.warehouse.returning.domain.model.ReturnRequestCodeFactory;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

public class ReturnRequestCodeIssuer {

    private final ReturnRequestCodeRepository returnRequestCodeRepository;
    private final ReturnRequestCodeFactory returnRequestCodeFactory;
    private final ReturnRequestCodePolicy returnRequestCodePolicy;
    private final DomainEventPublisher domainEventPublisher;
    private final Clock clock;

    public ReturnRequestCodeIssuer(final ReturnRequestCodeRepository returnRequestCodeRepository,
                                   final ReturnRequestCodeFactory returnRequestCodeFactory,
                                   final ReturnRequestCodePolicy returnRequestCodePolicy,
                                   final DomainEventPublisher domainEventPublisher,
                                   final Clock clock) {
        this.returnRequestCodeRepository = returnRequestCodeRepository;
        this.returnRequestCodeFactory = returnRequestCodeFactory;
        this.returnRequestCodePolicy = returnRequestCodePolicy;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    public void issue(final ReturnRequestShipment shipment, final OperatorId operatorId) {
        final Instant now = clock.instant();
        final long issuedInWindow = returnRequestCodeRepository.countIssuedSince(shipment.shipmentId(),
                now.minus(returnRequestCodePolicy.issueWindow()));
        if (!returnRequestCodePolicy.allowsIssuing(issuedInWindow)) {
            throw new ReturnRequestCodeRequestsExceededException();
        }
        returnRequestCodeRepository.findActive(shipment.shipmentId(), now).ifPresent(activeCode -> {
            activeCode.revoke(now);
            returnRequestCodeRepository.save(activeCode);
        });
        final ReturnRequestCode code = returnRequestCodeFactory.issue(shipment, operatorId);
        returnRequestCodeRepository.save(code);
        domainEventPublisher.publish(new ReturnRequestCodeIssued(shipment, code.state(), now));
    }
}
