package com.warehouse.delivery.application.listener;

import static com.warehouse.delivery.domain.model.DeliveryFixture.failedDelivery;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.delivery.domain.event.DeliveryAccepted;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

class DeliveryAuditLogTranslatorTest {

    private static final Instant TIMESTAMP = Instant.parse("2026-12-28T10:00:00Z");
    private static final DeliverySnapshot DELIVERY = failedDelivery().snapshot();

    private final DeliveryAuditLogTranslator translator = new DeliveryAuditLogTranslator();

    @ParameterizedTest
    @MethodSource("deliveryEvents")
    void shouldRecordActionOfDeliveryEvent(final DeliveryChanged event, final String expectedAction) {
        final AuditLogEntryData entry = translator.translate(event).payload();

        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.DELIVERY);
        assertThat(entry.resourceId()).isEqualTo(AuditLogResourceIdDto.of(DELIVERY.deliveryId().getId()));
        assertThat(entry.action()).isEqualTo(expectedAction);
        assertThat(entry.occurredAt()).isEqualTo(TIMESTAMP);
        assertThat(entry.changes()).isEmpty();
    }

    private static Stream<Arguments> deliveryEvents() {
        return Stream.of(
                Arguments.of(new DeliveryCreated(DELIVERY, TIMESTAMP), "CREATED"),
                Arguments.of(new DeliveryAccepted(DELIVERY, TIMESTAMP), "MODIFIED"),
                Arguments.of(new DeliveryModified(DELIVERY, TIMESTAMP), "MODIFIED"),
                Arguments.of(new DeliveryAttemptRecorded(DELIVERY, TIMESTAMP), "ATTEMPT_RECORDED"),
                Arguments.of(new DeliveryCompleted(DELIVERY, TIMESTAMP), "COMPLETED"),
                Arguments.of(new DeliveryCanceled(DELIVERY, TIMESTAMP), "CANCELED"));
    }
}
