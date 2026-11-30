package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.infrastructure.adapter.primary.api.FakeGatewayOutcome;
import com.warehouse.billing.payment.infrastructure.adapter.primary.api.PaymentApiResponse;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.PaymentWebMapper;
import com.warehouse.commonassets.identificator.PaymentId;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/billing/dev/fake-gateway")
@ConditionalOnProperty(name = "billing.payment-gateway", havingValue = "fake")
public class FakeGatewayController {

    private final PaymentPort paymentPort;

    private final PaymentWebMapper paymentWebMapper;

    public FakeGatewayController(final PaymentPort paymentPort, final PaymentWebMapper paymentWebMapper) {
        this.paymentPort = paymentPort;
        this.paymentWebMapper = paymentWebMapper;
    }

    @PostMapping("/{paymentId}/{outcome}")
    public ResponseEntity<PaymentApiResponse> complete(@PathVariable final PaymentId paymentId,
                                                       @PathVariable final FakeGatewayOutcome outcome) {
        return ResponseEntity.of(this.paymentPort.findById(paymentId)
                .map(payment -> FakeGatewayOutcome.COMPLETED.equals(outcome)
                        ? this.paymentPort.confirmOnlinePayment(this.paymentWebMapper.toFakeConfirmation(payment.id()))
                        : payment)
                .map(this.paymentWebMapper::toResponse));
    }
}
