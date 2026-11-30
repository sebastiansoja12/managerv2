package com.warehouse.billing.payment.application.service;

import com.warehouse.billing.payment.application.port.primary.command.ChangeManualPaymentCommand;
import com.warehouse.billing.payment.application.port.primary.command.RecordManualPaymentCommand;
import com.warehouse.billing.payment.application.port.secondary.PaymentActorServicePort;
import com.warehouse.billing.payment.application.port.secondary.PaymentRepository;
import com.warehouse.billing.payment.domain.event.ManualPaymentChanged;
import com.warehouse.billing.payment.domain.event.ManualPaymentRecorded;
import com.warehouse.billing.payment.domain.exception.PaymentException;
import com.warehouse.billing.payment.domain.model.Payment;
import com.warehouse.billing.payment.domain.service.PaymentFactory;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

import java.time.Clock;

public class ManualPaymentService {

    private final PaymentRepository paymentRepository;

    private final PaymentFactory paymentFactory;

    private final PaymentActorServicePort paymentActorServicePort;

    private final DomainEventPublisher domainEventPublisher;

    private final Clock clock;

    public ManualPaymentService(final PaymentRepository paymentRepository,
                                final PaymentFactory paymentFactory,
                                final PaymentActorServicePort paymentActorServicePort,
                                final DomainEventPublisher domainEventPublisher,
                                final Clock clock) {
        this.paymentRepository = paymentRepository;
        this.paymentFactory = paymentFactory;
        this.paymentActorServicePort = paymentActorServicePort;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    public Payment record(final RecordManualPaymentCommand command) {
        final Payment payment = this.paymentFactory.createManual(command.paymentId(), command.invoiceId(),
                command.amount(), command.method(), command.paidAt(), command.deadline(),
                this.paymentActorServicePort.currentActor(), command.buyerTaxId());
        this.paymentRepository.save(payment);
        this.domainEventPublisher.publish(new ManualPaymentRecorded(payment.snapshot(), this.clock.instant()));
        return payment;
    }

    public Payment change(final ChangeManualPaymentCommand command) {
        final Payment payment = this.paymentRepository.findById(command.paymentId())
                .orElseThrow(() -> new PaymentException(PaymentException.Reason.NOT_FOUND,
                        "Payment " + command.paymentId().value() + " was not found"));
        payment.changeManualPayment(command.method(), command.paidAt());
        this.paymentRepository.save(payment);
        this.domainEventPublisher.publish(new ManualPaymentChanged(payment.snapshot(), this.clock.instant()));
        return payment;
    }
}
