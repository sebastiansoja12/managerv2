package com.warehouse.billing.payment.configuration;

import com.warehouse.billing.payment.infrastructure.adapter.secondary.gateway.FakePaymentGatewayClient;
import com.warehouse.billing.payment.infrastructure.adapter.secondary.gateway.StripePaymentGatewayClient;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentConfigurationTest {

    private static final String FAKE_GATEWAY_URL = "http://localhost:8080/v1/api/billing/dev/fake-gateway";

    private final PaymentConfiguration configuration = new PaymentConfiguration();

    @Test
    void shouldFailStartupWithoutPaymentGatewayConfigured() {
        assertThatThrownBy(() -> this.configuration.paymentGatewayServicePort("", FAKE_GATEWAY_URL, "", "", ""))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("billing.payment-gateway")
                .hasMessageContaining("BILLING_PAYMENT_GATEWAY");
    }

    @Test
    void shouldFailStartupWithInvalidPaymentGateway() {
        assertThatThrownBy(() -> this.configuration.paymentGatewayServicePort("paypal", FAKE_GATEWAY_URL, "", "",
                ""))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("paypal");
    }

    @Test
    void shouldUseFakeGatewayOnlyWhenConfigured() {
        assertThat(this.configuration.paymentGatewayServicePort("fake", FAKE_GATEWAY_URL, "", "", ""))
                .isInstanceOf(FakePaymentGatewayClient.class);
        assertThat(this.configuration.paymentGatewayServicePort("stripe", FAKE_GATEWAY_URL, "sk_test_1",
                "http://localhost:3000/payment/success", "http://localhost:3000/payment/cancel"))
                .isInstanceOf(StripePaymentGatewayClient.class);
    }
}
