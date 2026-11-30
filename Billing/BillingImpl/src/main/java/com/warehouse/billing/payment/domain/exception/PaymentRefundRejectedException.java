package com.warehouse.billing.payment.domain.exception;

public class PaymentRefundRejectedException extends PaymentException {

    private final String gatewayErrorCode;

    public PaymentRefundRejectedException(final String gatewayErrorCode) {
        super(Reason.ILLEGAL_STATE, "Payment gateway rejected the refund");
        this.gatewayErrorCode = gatewayErrorCode;
    }

    public String gatewayErrorCode() {
        return gatewayErrorCode;
    }
}
