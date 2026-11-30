package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.api.event.InvoiceIssuedIntegrationEvent;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.application.port.primary.command.OpenPaymentCommand;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.PaymentIntegrationEventMapper;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.billing.payment.domain.exception.PaymentException;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.PaymentStateDto;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PaymentShipmentIntegrationListenerTest {

    private PaymentPort paymentPort;

    private PaymentShipmentIntegrationListener listener;

    @BeforeEach
    void setUp() {
        this.paymentPort = mock(PaymentPort.class);
        this.listener = new PaymentShipmentIntegrationListener(this.paymentPort, new PaymentIntegrationEventMapper());
    }

    @Test
    void shouldOpenPaymentForIssuedInvoice() {
        this.listener.handle(invoiceIssued("INVOICE", new PriceQuoteId(20L)));

        final OpenPaymentCommand command = captureCommand();
        assertThat(command.priceQuoteId()).isEqualTo(new PriceQuoteId(20L));
        assertThat(command.paymentRequired()).isTrue();
    }

    @Test
    void shouldNotOpenPaymentForCorrection() {
        this.listener.handle(invoiceIssued("CORRECTION", new PriceQuoteId(20L)));

        verifyNoInteractions(this.paymentPort);
    }

    @Test
    void shouldNotOpenPaymentWhenInvoiceHasNoQuote() {
        this.listener.handle(invoiceIssued("INVOICE", null));

        verifyNoInteractions(this.paymentPort);
    }

    @Test
    void shouldHandleCanceledShipmentWithQuote() {
        this.listener.handle(canceled(new PriceQuoteId(20L)));

        verify(this.paymentPort).handleShipmentCanceled(new PriceQuoteId(20L), ShipmentStatus.CREATED);
    }

    @Test
    void shouldIgnoreCanceledShipmentWithoutQuote() {
        this.listener.handle(canceled(null));

        verifyNoInteractions(this.paymentPort);
    }

    @Test
    void shouldNotPoisonConsumerWhenPaymentCannotBeChanged() {
        doThrow(new PaymentException(PaymentException.Reason.ILLEGAL_STATE, "Payment cannot be refunded"))
                .when(this.paymentPort).handleShipmentCanceled(new PriceQuoteId(20L), ShipmentStatus.CREATED);

        assertThatCode(() -> this.listener.handle(canceled(new PriceQuoteId(20L)))).doesNotThrowAnyException();
    }

    @Test
    void shouldRetryCanceledShipmentWhenGatewayFails() {
        doThrow(new PaymentException(PaymentException.Reason.GATEWAY_FAILURE, "Payment gateway is unavailable"))
                .when(this.paymentPort).handleShipmentCanceled(new PriceQuoteId(20L), ShipmentStatus.CREATED);

        assertThatThrownBy(() -> this.listener.handle(canceled(new PriceQuoteId(20L))))
                .isInstanceOf(PaymentException.class);
    }

    private ShipmentCanceledIntegrationEvent canceled(final PriceQuoteId priceQuoteId) {
        final LocalDateTime createdAt = LocalDateTime.of(2026, 11, 24, 9, 0);
        return new ShipmentCanceledIntegrationEvent(new ShipmentEventData(new ShipmentId(10L), null, null, null,
                null, null, null, createdAt, createdAt, false, false, null, new TrackingNumber("TRK-10"), null, null,
                null, "INTERNAL", PaymentStateDto.PAID, priceQuoteId, null), ShipmentStatus.CREATED);
    }

    private OpenPaymentCommand captureCommand() {
        final ArgumentCaptor<OpenPaymentCommand> command = ArgumentCaptor.forClass(OpenPaymentCommand.class);
        verify(this.paymentPort).open(command.capture());
        return command.getValue();
    }

    private InvoiceIssuedIntegrationEvent invoiceIssued(final String type, final PriceQuoteId priceQuoteId) {
        return new InvoiceIssuedIntegrationEvent(new InvoiceId(8L), "FV/2026/11/0001", type, priceQuoteId, null,
                "pl", null);
    }
}
