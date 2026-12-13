package com.warehouse.handovertoken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.TrackingNumber;
import com.warehouse.handovertoken.infrastructure.adapter.primary.kafka.event.HandoverTokenRequestedIntegrationEvent;

import tools.jackson.databind.json.JsonMapper;

class HandoverTokenRequestedIntegrationEventTest {

    private static final String REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT = """
            {
              "requestId": "5f1d2c3e-1a2b-4c5d-8e9f-0a1b2c3d4e5f",
              "shipmentId": {"value": 1},
              "trackingNumber": {"value": "TRK-1"},
              "operatorId": {"value": 7},
              "recipientEmail": "recipient@example.com",
              "recipientFirstName": "Anna",
              "recipientCountryCode": "PL",
              "requestedAt": "2026-12-13T10:00:00Z",
              "unknownField": "ignored"
            }
            """;

    private final JsonMapper jsonMapper = JsonMapper.builder().configureForJackson2().build();

    @Test
    void shouldReadRequestPublishedByShipmentManagement() {
        final HandoverTokenRequestedIntegrationEvent event = jsonMapper.readValue(
                REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT, HandoverTokenRequestedIntegrationEvent.class);

        assertThat(event.requestId()).isEqualTo(UUID.fromString("5f1d2c3e-1a2b-4c5d-8e9f-0a1b2c3d4e5f"));
        assertThat(event.shipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(event.trackingNumber()).isEqualTo(new TrackingNumber("TRK-1"));
        assertThat(event.operatorId()).isEqualTo(new OperatorId(7L));
        assertThat(event.recipientEmail()).isEqualTo("recipient@example.com");
        assertThat(event.recipientFirstName()).isEqualTo("Anna");
        assertThat(event.recipientCountryCode()).isEqualTo("PL");
        assertThat(event.requestedAt()).isEqualTo(Instant.parse("2026-12-13T10:00:00Z"));
    }

    @Test
    void shouldReadRequestedAtWrittenAsNumericSeconds() {
        final HandoverTokenRequestedIntegrationEvent event = read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT
                .replace("\"2026-12-13T10:00:00Z\"", "1765620000"));

        assertThat(event.requestedAt()).isEqualTo(Instant.parse("2025-12-13T10:00:00Z"));
    }

    @Test
    void shouldReadRequestedAtWrittenAsFractionalNumericSeconds() {
        final HandoverTokenRequestedIntegrationEvent event = read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT
                .replace("\"2026-12-13T10:00:00Z\"", "1765620000.123456789"));

        assertThat(event.requestedAt()).isEqualTo(Instant.parse("2025-12-13T10:00:00.123456789Z"));
    }

    @Test
    void shouldRejectRequestWithoutShipmentId() {
        assertThatThrownBy(() -> read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT.replace("\"shipmentId\"", "\"other\"")))
                .hasStackTraceContaining("shipmentId");
    }

    @Test
    void shouldRejectRequestWithoutOperatorId() {
        assertThatThrownBy(() -> read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT.replace("\"operatorId\"", "\"other\"")))
                .hasStackTraceContaining("operatorId");
    }

    @Test
    void shouldRejectRequestWithoutRequestedAt() {
        assertThatThrownBy(() -> read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT.replace("\"requestedAt\"", "\"other\"")))
                .hasStackTraceContaining("requestedAt");
    }

    @Test
    void shouldRejectRequestWithBlankEmail() {
        assertThatThrownBy(() -> read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT
                .replace("recipient@example.com", " ")))
                .hasStackTraceContaining("recipientEmail");
    }

    @Test
    void shouldNotExposeRecipientInRequestToString() {
        final HandoverTokenRequestedIntegrationEvent event = read(REQUEST_PUBLISHED_BY_SHIPMENT_MANAGEMENT);

        assertThat(event.toString()).doesNotContain("recipient@example.com").doesNotContain("Anna");
    }

    private HandoverTokenRequestedIntegrationEvent read(final String json) {
        return jsonMapper.readValue(json, HandoverTokenRequestedIntegrationEvent.class);
    }
}
