package com.warehouse.billing.payment.application.service;

import com.warehouse.billing.payment.application.port.secondary.LateChargeRefundRepository;
import com.warehouse.billing.payment.application.port.secondary.PaymentGatewayServicePort;
import com.warehouse.billing.payment.domain.event.LateChargeRefundRejected;
import com.warehouse.billing.payment.domain.exception.PaymentException;
import com.warehouse.billing.payment.domain.exception.PaymentRefundRejectedException;
import com.warehouse.billing.payment.domain.model.Payment;
import com.warehouse.billing.payment.domain.service.LateChargeRefundFactory;
import com.warehouse.billing.payment.domain.vo.CheckoutSession;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.util.Optional;

public class LateChargeRefundService {

    private static final Logger log = LoggerFactory.getLogger(LateChargeRefundService.class);

    private final LateChargeRefundRepository lateChargeRefundRepository;

    private final PaymentGatewayServicePort paymentGatewayServicePort;

    private final LateChargeRefundFactory lateChargeRefundFactory;

    private final DomainEventPublisher domainEventPublisher;

    private final Clock clock;

    public LateChargeRefundService(final LateChargeRefundRepository lateChargeRefundRepository,
                                   final PaymentGatewayServicePort paymentGatewayServicePort,
                                   final LateChargeRefundFactory lateChargeRefundFactory,
                                   final DomainEventPublisher domainEventPublisher,
                                   final Clock clock) {
        this.lateChargeRefundRepository = lateChargeRefundRepository;
        this.paymentGatewayServicePort = paymentGatewayServicePort;
        this.lateChargeRefundFactory = lateChargeRefundFactory;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    public void refund(final Payment payment, final String gatewayReference, final String gatewayPaymentIntent) {
        final String chargedSession = Optional.ofNullable(gatewayReference)
                .or(() -> payment.checkoutSession().map(CheckoutSession::gatewayReference))
                .orElseThrow(() -> new PaymentException(PaymentException.Reason.ILLEGAL_STATE,
                        "Late charge of payment in status " + payment.status()
                                + " cannot be refunded without a checkout session"));
        if (this.lateChargeRefundRepository.exists(chargedSession)) {
            return;
        }
        try {
            this.paymentGatewayServicePort.refundLateCharge(chargedSession, payment.id());
        } catch (final PaymentRefundRejectedException exception) {
            log.error("Payment gateway rejected the refund of late charge {} of payment {} with code {}, "
                    + "the charge must be refunded manually", chargedSession, payment.id().value(),
                    exception.gatewayErrorCode());
            this.lateChargeRefundRepository.save(this.lateChargeRefundFactory.createRejected(payment, chargedSession,
                    gatewayPaymentIntent, exception.gatewayErrorCode()));
            this.domainEventPublisher.publish(new LateChargeRefundRejected(payment.snapshot(),
                    exception.gatewayErrorCode(), this.clock.instant()));
            return;
        }
        this.lateChargeRefundRepository.save(this.lateChargeRefundFactory.create(payment, chargedSession,
                gatewayPaymentIntent));
        log.info("Late charge of payment {} in status {} was refunded", payment.id().value(), payment.status());
    }
}
