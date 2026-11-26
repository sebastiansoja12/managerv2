package com.warehouse.billing.payment.application.listener;

import com.warehouse.billing.api.event.PaymentRefundedIntegrationEvent;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.model.Money;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentRefundedIntegrationEventSerializationTest {

    private static final Instant REFUNDED_AT = Instant.parse("2026-11-24T12:00:00Z");

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void shouldSerializeAmountWithoutMoneyHelperProperties() {
        final PaymentRefundedIntegrationEvent event = new PaymentRefundedIntegrationEvent(new PriceQuoteId(20L),
                new PaymentId(1L), Money.from(new BigDecimal("17.22"), Currency.PLN), REFUNDED_AT);

        final String json = this.jsonMapper.writeValueAsString(event);
        final PaymentRefundedIntegrationEvent restored = this.jsonMapper.readValue(json,
                PaymentRefundedIntegrationEvent.class);

        final JsonNode amount = this.jsonMapper.readTree(json).get("amount");
        assertThat(amount.propertyNames()).containsExactlyInAnyOrder("amount", "currency");
        assertThat(restored.priceQuoteId()).isEqualTo(new PriceQuoteId(20L));
        assertThat(restored.paymentId()).isEqualTo(new PaymentId(1L));
        assertThat(restored.amount().getAmount()).isEqualByComparingTo("17.22");
        assertThat(restored.amount().getCurrency()).isEqualTo(Currency.PLN);
        assertThat(restored.refundedAt()).isEqualTo(REFUNDED_AT);
    }
}
