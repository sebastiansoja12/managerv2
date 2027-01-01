package com.warehouse.mail.infrastructure.adapter.primary.kafka;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.mail.application.port.primary.MailPort;
import com.warehouse.mail.domain.model.MailMessage;
import com.warehouse.mail.domain.model.MailRequest;
import com.warehouse.mail.domain.vo.ShipmentNotificationPolicy;
import com.warehouse.shipment.api.event.ShipmentChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDeliveredIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDestinationChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentExceptionReportedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentOutForDeliveryIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentStatusChangedIntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.warehouse.mail.MailFixture.party;
import static com.warehouse.mail.MailFixture.shipment;
import static com.warehouse.mail.MailFixture.shipmentMailRequestMapper;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MailKafkaListenerTest {

    private static final TenantId TENANT_ID = TenantId.of(3L);

    private final RecordingMailPort mailPort = new RecordingMailPort();
    private final Map<TenantId, ShipmentNotificationPolicy> policies = new HashMap<>();
    private final MailKafkaListener listener = new MailKafkaListener(mailPort, shipmentMailRequestMapper(),
            tenantId -> policies.getOrDefault(tenantId, ShipmentNotificationPolicy.unrestricted()));
    private final ShipmentEventData shipment = shipment(ShipmentStatus.SENT,
            party("Jan", "jan@example.com", "PL"), party("Anna", "anna@example.com", "PL"));

    @Test
    void shouldSendShipmentCreatedMails() {
        listener.handle(new ShipmentCreatedIntegrationEvent(shipment, null));

        assertEquals(List.of("shipment.created.sender", "shipment.created.recipient"), mailPort.templateKeys());
    }

    @Test
    void shouldSendStatusChangedMails() {
        listener.handle(new ShipmentStatusChangedIntegrationEvent(shipment));

        assertEquals(List.of("shipment.status.sent.sender", "shipment.status.sent.recipient"), mailPort.templateKeys());
    }

    @Test
    void shouldNotSubscribeToOtherEventsFromSharedShipmentTopic() {
        final List<Class<?>> handledEventTypes = Arrays.stream(MailKafkaListener.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(IntegrationEventListener.class))
                .<Class<?>>map(method -> method.getParameterTypes()[0])
                .toList();

        assertEquals(false, handledEventTypes.stream()
                .anyMatch(eventType -> eventType.isAssignableFrom(ShipmentDestinationChangedIntegrationEvent.class)));
    }

    @Test
    void shouldSendOutForDeliveryMails() {
        listener.handle(new ShipmentOutForDeliveryIntegrationEvent(shipment));

        assertEquals(List.of("shipment.out-for-delivery.sender", "shipment.out-for-delivery.recipient"),
                mailPort.templateKeys());
    }

    @Test
    void shouldSendDeliveredMails() {
        listener.handle(new ShipmentDeliveredIntegrationEvent(shipment));

        assertEquals(List.of("shipment.delivered.sender", "shipment.delivered.recipient"), mailPort.templateKeys());
    }

    @Test
    void shouldSkipRecipientMailsDisabledByTenantConfiguration() {
        policies.put(TENANT_ID, new ShipmentNotificationPolicy(false, false, false, true));

        listener.handle(tenantEvent(new ShipmentCreatedIntegrationEvent(shipment, null)));
        listener.handle(tenantEvent(new ShipmentOutForDeliveryIntegrationEvent(shipment)));
        listener.handle(tenantEvent(new ShipmentDeliveredIntegrationEvent(shipment)));

        assertEquals(List.of("shipment.created.sender", "shipment.out-for-delivery.sender",
                "shipment.delivered.sender"), mailPort.templateKeys());
    }

    @Test
    void shouldApplyTenantConfigurationPerMilestone() {
        policies.put(TENANT_ID, new ShipmentNotificationPolicy(false, true, false, true));

        listener.handle(tenantEvent(new ShipmentCreatedIntegrationEvent(shipment, null)));
        listener.handle(tenantEvent(new ShipmentOutForDeliveryIntegrationEvent(shipment)));

        assertEquals(List.of("shipment.created.sender", "shipment.out-for-delivery.sender",
                "shipment.out-for-delivery.recipient"), mailPort.templateKeys());
    }

    @ParameterizedTest
    @CsvSource({
            "DELIVERY_ATTEMPT_FAILED, shipment.exception.delivery_attempt_failed.sender",
            "DAMAGED, shipment.exception.damaged.sender",
            "INVALID_ADDRESS, shipment.exception.invalid_address.sender"
    })
    void shouldNotifyOnlySenderAboutReportedException(final ShipmentExceptionType exceptionType,
                                                      final String templateKey) {
        listener.handle(tenantEvent(new ShipmentExceptionReportedIntegrationEvent(shipment, exceptionType)));

        assertEquals(List.of(templateKey), mailPort.templateKeys());
    }

    @ParameterizedTest
    @EnumSource(ShipmentExceptionType.class)
    void shouldNotNotifySenderAboutReportedExceptionWhenTenantTurnedItOff(final ShipmentExceptionType exceptionType) {
        policies.put(TENANT_ID, new ShipmentNotificationPolicy(true, true, true, false));

        listener.handle(tenantEvent(new ShipmentExceptionReportedIntegrationEvent(shipment, exceptionType)));

        assertEquals(List.of(), mailPort.templateKeys());
    }

    @ParameterizedTest
    @EnumSource(value = ShipmentStatus.class, names = {"LOST", "RETURN"})
    void shouldNotifySenderAboutLostOrReturnedShipmentOnlyWhenTenantAllowsIt(final ShipmentStatus status) {
        final ShipmentEventData exceptional = shipment(status, party("Jan", "jan@example.com", "PL"),
                party("Anna", "anna@example.com", "PL"));
        final String template = "shipment.status." + status.name().toLowerCase(Locale.ROOT);

        listener.handle(tenantEvent(new ShipmentStatusChangedIntegrationEvent(exceptional)));
        policies.put(TENANT_ID, new ShipmentNotificationPolicy(true, true, true, false));
        listener.handle(tenantEvent(new ShipmentStatusChangedIntegrationEvent(exceptional)));

        assertEquals(List.of(template + ".sender", template + ".recipient", template + ".recipient"),
                mailPort.templateKeys());
    }

    @Test
    void shouldKeepOtherSenderMailsWhenExceptionNotificationsAreTurnedOff() {
        policies.put(TENANT_ID, new ShipmentNotificationPolicy(true, true, true, false));

        listener.handle(tenantEvent(new ShipmentStatusChangedIntegrationEvent(shipment)));

        assertEquals(List.of("shipment.status.sent.sender", "shipment.status.sent.recipient"), mailPort.templateKeys());
    }

    private static <T extends ShipmentChangedIntegrationEvent> T tenantEvent(final T event) {
        event.assignTenantId(TENANT_ID);
        return event;
    }

    private static final class RecordingMailPort implements MailPort {

        private final List<MailRequest> requests = new ArrayList<>();

        @Override
        public void send(final List<MailRequest> mailRequests) {
            this.requests.addAll(mailRequests);
        }

        @Override
        public void send(final MailMessage mailMessage) {
        }

        List<String> templateKeys() {
            return this.requests.stream().map(MailRequest::templateKey).toList();
        }
    }
}
