package com.warehouse.shipment;

import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.api.event.snapshot.HandoverReceiptData;
import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.publication.DomainEventTranslationBridge;
import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import com.warehouse.commonassets.enumeration.CancellationReason;
import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.shipment.api.event.ShipmentHandedOverIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDeliveredIntegrationEvent;
import com.warehouse.shipment.api.event.HandoverTokenRequestedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDestinationChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentExceptionReportedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentOutForDeliveryIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentStatusChangedIntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.PaymentStateDto;
import com.warehouse.shipment.api.event.snapshot.ShipmentDeliveryData;
import com.warehouse.shipment.application.listener.ShipmentIntegrationEventTranslator;
import com.warehouse.shipment.application.port.secondary.ShipmentConfigurationPort;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.event.ShipmentHandedOver;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentCollected;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDelivered;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentExceptionReported;
import com.warehouse.shipment.domain.event.ShipmentNoteAdded;
import com.warehouse.shipment.domain.event.ShipmentReturned;
import com.warehouse.shipment.domain.event.ShipmentSent;
import com.warehouse.shipment.domain.event.ShipmentSentOutForDelivery;
import com.warehouse.shipment.domain.event.ShipmentTypeChanged;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentEventDataMapper;

class ShipmentIntegrationEventTranslatorTest {

    private final List<IntegrationEvent> published = new ArrayList<>();
    private final Shipment shipment = DataTestCreator.shipment();
    private final ShipmentConfigurationPort shipmentConfigurationPort = mock(ShipmentConfigurationPort.class);
    private final TenantContextProvider tenantContextProvider = () -> Optional.of(
            new TenantDetails(new TenantId(7L), new UserId(3L), new DepartmentId(5L)));

    private DomainEventTranslationBridge bridge;

    @BeforeEach
    void setUp() {
        final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(TenantShipmentConfiguration.defaults());
        registry.postProcessAfterInitialization(
                new ShipmentIntegrationEventTranslator(new ShipmentEventDataMapper(), this.shipmentConfigurationPort,
                        this.tenantContextProvider), "shipmentTranslator");
        this.bridge = new DomainEventTranslationBridge(registry, this.published::add);
    }

    @Test
    void shouldPublishCreatedIntegrationEventWithDeliveryData() {
        final ShipmentDeliveryPlan deliveryPlan = new ShipmentDeliveryPlan(new DepartmentId(9L),
                new DepartmentId(10L), PickupMethod.PICKUP_POINT, DeliveryMethod.LOCKER, null, null);

        this.bridge.onDomainEvent(new ShipmentCreated(this.shipment.snapshot(), deliveryPlan, Instant.now()));

        assertPublished(ShipmentCreatedIntegrationEvent.class);
        final ShipmentCreatedIntegrationEvent event = (ShipmentCreatedIntegrationEvent) this.published.getFirst();
        assertEquals(new DepartmentId(9L), event.delivery().originDepartmentId());
        assertEquals(new DepartmentId(10L), event.delivery().destinationDepartmentId());
        assertEquals(ShipmentDeliveryData.PickupMethod.PICKUP_POINT, event.delivery().pickupMethod());
        assertEquals(ShipmentDeliveryData.DeliveryMethod.LOCKER, event.delivery().deliveryMethod());
    }

    @Test
    void shouldPublishReportedExceptionWithItsType() {
        this.bridge.onDomainEvent(new ShipmentExceptionReported(this.shipment.snapshot(),
                ShipmentExceptionType.INVALID_ADDRESS, Instant.now()));

        assertPublished(ShipmentExceptionReportedIntegrationEvent.class);
        assertEquals(ShipmentExceptionType.INVALID_ADDRESS,
                ((ShipmentExceptionReportedIntegrationEvent) this.published.getFirst()).exceptionType());
    }

    @Test
    void shouldPublishCreatedIntegrationEventWithoutDeliveryDataForDerivedShipment() {
        this.bridge.onDomainEvent(new ShipmentCreated(this.shipment.snapshot(),
                new ShipmentDerivation(new ShipmentId(7L), ShipmentDerivationType.RETURN, new DepartmentId(9L)),
                Instant.now()));

        assertPublished(ShipmentCreatedIntegrationEvent.class);
        final ShipmentCreatedIntegrationEvent event = (ShipmentCreatedIntegrationEvent) this.published.getFirst();
        assertNull(event.delivery());
        assertEquals(new DepartmentId(9L), event.derivedDestinationDepartmentId());
    }

    @Test
    void shouldPublishOnlyStatusChangedForStatusChangesWithoutDedicatedEvent() {
        this.bridge.onDomainEvent(new ShipmentSent(this.shipment.snapshot(), Instant.now()));
        this.bridge.onDomainEvent(new ShipmentCollected(this.shipment.snapshot(), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentStatusChangedIntegrationEvent.class);
    }

    @Test
    void shouldPublishSingleStatusChangedWhenShipmentIsReturned() {
        this.bridge.onDomainEvent(new ShipmentReturned(this.shipment.snapshot(), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class);
    }

    @Test
    void shouldPublishStatusChangedWhenTypeChangeRedirectsShipment() {
        final ShipmentSnapshot previousSnapshot = this.shipment.snapshot();
        this.shipment.changeToChildShipment(new ShipmentId(987654L));

        this.bridge.onDomainEvent(
                new ShipmentTypeChanged(previousSnapshot, this.shipment.snapshot(), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class);
        assertEquals(ShipmentStatus.REDIRECT,
                ((ShipmentStatusChangedIntegrationEvent) this.published.getFirst()).payload().shipmentStatus());
    }

    @Test
    void shouldNotPublishWhenTypeChangeKeepsStatus() {
        this.bridge.onDomainEvent(
                new ShipmentTypeChanged(this.shipment.snapshot(), this.shipment.snapshot(), Instant.now()));

        assertThat(this.published).isEmpty();
    }

    @Test
    void shouldPublishStatusChangedAndDestinationChangedWhenDestinationChanges() {
        this.bridge.onDomainEvent(new ShipmentDestinationChanged(this.shipment.snapshot(), new DepartmentId(8L),
                Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentDestinationChangedIntegrationEvent.class);
    }

    @Test
    void shouldPublishStatusChangedAndCanceledWhenShipmentIsCanceled() {
        this.bridge.onDomainEvent(new ShipmentCanceled(this.shipment.snapshot(), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentCanceledIntegrationEvent.class);
    }

    @Test
    void shouldPublishPreviousStatusAndPaymentStateWhenShipmentIsCanceled() {
        final ShipmentSnapshot previousSnapshot = this.shipment.snapshot();
        this.shipment.markAsCanceledWithoutPolicy(CancellationReason.CUSTOMER_REQUEST, LocalDateTime.now());

        this.bridge.onDomainEvent(new ShipmentCanceled(previousSnapshot, this.shipment.snapshot(), Instant.now()));

        final ShipmentCanceledIntegrationEvent event = (ShipmentCanceledIntegrationEvent) this.published.get(1);
        assertEquals(ShipmentStatus.CREATED, event.previousStatus());
        assertEquals(ShipmentStatus.CANCELED, event.payload().shipmentStatus());
        assertEquals(PaymentStateDto.NOT_REQUIRED, event.payload().paymentState());
    }

    @Test
    void shouldPublishStatusChangedAndDeliveredWhenShipmentIsDelivered() {
        this.bridge.onDomainEvent(new ShipmentDelivered(this.shipment.snapshot(), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentDeliveredIntegrationEvent.class);
        assertNull(((ShipmentDeliveredIntegrationEvent) this.published.get(1)).handoverReceipt());
    }

    @Test
    void shouldPublishHandoverReceiptWithDeliveredEvent() {
        this.bridge.onDomainEvent(new ShipmentDelivered(this.shipment.snapshot(),
                new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5"), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentDeliveredIntegrationEvent.class);
        assertEquals(new HandoverReceiptData(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5"),
                ((ShipmentDeliveredIntegrationEvent) this.published.get(1)).handoverReceipt());
    }

    @Test
    void shouldPublishStatusChangedAndHandedOverWithSignatureIdWhenShipmentIsHandedOver() {
        final Instant handedOverAt = Instant.parse("2026-12-14T10:00:00Z");

        this.bridge.onDomainEvent(new ShipmentHandedOver(this.shipment.snapshot(), this.shipment.snapshot(),
                new SignatureId(55L), new HandoverReceipt(HandoverPlace.SAFE_PLACE, null, "za furtką"), handedOverAt));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentHandedOverIntegrationEvent.class);
        final ShipmentHandedOverIntegrationEvent event =
                (ShipmentHandedOverIntegrationEvent) this.published.get(1);
        assertEquals(this.shipment.getShipmentId(), event.shipmentId());
        assertEquals(new SignatureId(55L), event.signatureId());
        assertEquals(new HandoverReceiptData(HandoverPlace.SAFE_PLACE, null, "za furtką"), event.handoverReceipt());
        assertEquals(handedOverAt, event.handedOverAt());
    }

    @Test
    void shouldPublishStatusChangedAndOutForDeliveryWhenShipmentIsSentOutForDelivery() {
        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentOutForDeliveryIntegrationEvent.class);
    }

    @Test
    void shouldRequestHandoverTokenWhenRequired() {
        requireHandoverToken();
        final Instant sentOutAt = Instant.parse("2026-12-13T10:00:00Z");

        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                sentOutAt));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentOutForDeliveryIntegrationEvent.class,
                HandoverTokenRequestedIntegrationEvent.class);
        final HandoverTokenRequestedIntegrationEvent request =
                (HandoverTokenRequestedIntegrationEvent) this.published.get(2);
        assertThat(request.requestId()).isNotNull();
        assertEquals(this.shipment.getShipmentId(), request.shipmentId());
        assertEquals(this.shipment.snapshot().trackingNumber(), request.trackingNumber());
        assertEquals(new TenantId(7L), request.tenantId());
        assertEquals("test@test.pl", request.recipientEmail());
        assertEquals("test", request.recipientFirstName());
        assertEquals("DE", request.recipientCountryCode());
        assertEquals(sentOutAt, request.requestedAt());
    }

    @Test
    void shouldRequestHandoverTokenWithNewRequestIdEachTimeShipmentIsSentOutForDelivery() {
        requireHandoverToken();

        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                Instant.now()));
        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                Instant.now()));

        final List<UUID> requestIds = this.published.stream()
                .filter(HandoverTokenRequestedIntegrationEvent.class::isInstance)
                .map(HandoverTokenRequestedIntegrationEvent.class::cast)
                .map(HandoverTokenRequestedIntegrationEvent::requestId)
                .toList();
        assertThat(requestIds).hasSize(2).doesNotHaveDuplicates();
    }

    @Test
    void shouldNotRequestHandoverTokenWhenSwitchedOff() {
        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentOutForDeliveryIntegrationEvent.class);
    }

    @Test
    void shouldNotRequestHandoverTokenWithoutRecipientEmail() {
        requireHandoverToken();
        final ShipmentSnapshot withoutEmail = shipmentWithRecipientEmail(null).snapshot();
        final ShipmentSnapshot withBlankEmail = shipmentWithRecipientEmail(" ").snapshot();

        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(withoutEmail, withoutEmail, Instant.now()));
        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(withBlankEmail, withBlankEmail, Instant.now()));

        assertThat(this.published).noneMatch(HandoverTokenRequestedIntegrationEvent.class::isInstance);
        assertThat(this.published).hasSize(4);
    }

    @Test
    void shouldNotExposeRecipientInRequestToString() {
        requireHandoverToken();

        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                Instant.now()));

        assertThat(this.published.get(2).toString()).doesNotContain("test@test.pl").doesNotContain("recipientFirstName");
    }

    @Test
    void shouldPublishOnlyOriginalEventsWhenConfigurationCannotBeRead() {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenThrow(new IllegalStateException("recipient@example.com"));

        this.bridge.onDomainEvent(new ShipmentSentOutForDelivery(this.shipment.snapshot(), this.shipment.snapshot(),
                Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentOutForDeliveryIntegrationEvent.class);
    }

    @Test
    void shouldPublishOnlyOriginalEventsWhenTenantContextIsMissing() {
        requireHandoverToken();
        final TenantContextProvider missingContext = Optional::empty;
        final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();
        registry.postProcessAfterInitialization(
                new ShipmentIntegrationEventTranslator(new ShipmentEventDataMapper(), this.shipmentConfigurationPort,
                        missingContext), "shipmentTranslator");

        new DomainEventTranslationBridge(registry, this.published::add).onDomainEvent(new ShipmentSentOutForDelivery(
                this.shipment.snapshot(), this.shipment.snapshot(), Instant.now()));

        assertPublished(ShipmentStatusChangedIntegrationEvent.class, ShipmentOutForDeliveryIntegrationEvent.class);
    }

    private void requireHandoverToken() {
        final TenantShipmentConfiguration defaults = TenantShipmentConfiguration.defaults();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(new TenantShipmentConfiguration(defaults.validationRules(), defaults.labelSettings(),
                        defaults.limits(), defaults.workflowSettings(), defaults.trackingNumberRule(),
                        defaults.notificationSettings(), false, defaults.features(), true));
    }

    private Shipment shipmentWithRecipientEmail(final String email) {
        final Party recipient = DataTestCreator.recipient();
        return ShipmentFixture.builder()
                .shipmentId(DataTestCreator.shipmentId())
                .sender(DataTestCreator.sender())
                .recipient(new Party(recipient.getFirstName(), recipient.getLastName(), email,
                        recipient.getTelephoneNumber(), "test", "00-000", "test", CountryCode.PL))
                .price(DataTestCreator.money())
                .trackingNumber(DataTestCreator.trackingNumber())
                .build();
    }

    @Test
    void shouldNotPublishIntegrationEventForNoteAdded() {
        this.bridge.onDomainEvent(new ShipmentNoteAdded(this.shipment.getShipmentId(), false, Instant.now()));

        assertThat(this.published).isEmpty();
    }

    private void assertPublished(final Class<?>... expectedTypes) {
        assertEquals(List.of(expectedTypes), this.published.stream().<Class<?>>map(Object::getClass).toList());
        assertThat(this.published).filteredOn(ShipmentChangedIntegrationEvent.class::isInstance)
                .allSatisfy(event -> assertEquals(this.shipment.getShipmentId(),
                        ((ShipmentChangedIntegrationEvent) event).payload().shipmentId()));
    }
}
