package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.CancellationReason;
import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.PricedShipment;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShipmentAggregateInvariantsTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final ShipmentId RELATED_SHIPMENT_ID = new ShipmentId(2L);
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("MGR-1");
    private static final Money PRICE = new Money(new BigDecimal("24.60"), Currency.PLN);
    private static final PriceQuoteId PRICE_QUOTE_ID = new PriceQuoteId(77L);

    private final ShipmentFactory shipmentFactory = new ShipmentFactory();

    @Test
    void shouldCreateUnpricedShipmentAsActiveParentWithoutRelation() {
        final Shipment shipment = newShipment(ShipmentStatus.CREATED, null);

        assertThat(shipment.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.CREATED);
        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.PARENT);
        assertThat(shipment.getShipmentRelatedId()).isNull();
        assertThat(shipment.getLocked()).isFalse();
        assertThat(shipment.getPaymentState()).isEqualTo(PaymentState.NOT_REQUIRED);
        assertThat(shipment.getPrice()).isNull();
        assertThat(shipment.getPriceQuoteId()).isNull();
        assertThat(shipment.getCreatedAt()).isNotNull().isEqualTo(shipment.getUpdatedAt());
        assertThat(shipment.getExternalShipmentId()).isNotNull();
        assertThat(shipment.getAcceptedAt()).isNull();
        assertThat(shipment.getCancelledAt()).isNull();
        assertThat(shipment.getVersion()).isNull();
    }

    @Test
    void shouldCreatePricedShipmentAsUnpaidWithQuoteAndPrice() {
        final Shipment shipment = newShipment(ShipmentStatus.CREATED, new PricedShipment(PRICE_QUOTE_ID, PRICE));

        assertThat(shipment.getPaymentState()).isEqualTo(PaymentState.UNPAID);
        assertThat(shipment.getPriceQuoteId()).isEqualTo(PRICE_QUOTE_ID);
        assertThat(shipment.getPrice()).isEqualTo(PRICE);
    }

    @Test
    void shouldDefaultSourceAndServiceLevelWhenCreatingShipment() {
        final Shipment shipment = this.shipmentFactory.create(SHIPMENT_ID, party("Jan"), party("Anna"),
                TRACKING_NUMBER, ShipmentStatus.PLANNED, ShipmentPriority.MEDIUM, null, null, null, null, null,
                null, null, null, null, null);

        assertThat(shipment.getSource()).isEqualTo(ShipmentSource.WEB);
        assertThat(shipment.getServiceLevel()).isEqualTo(ShipmentServiceLevel.STANDARD);
    }

    @ParameterizedTest
    @EnumSource(value = ShipmentStatus.class, names = {"PLANNED", "CREATED", "PREPARED"},
            mode = EnumSource.Mode.EXCLUDE)
    void shouldRejectCreatingShipmentOutsideInitialStatuses(final ShipmentStatus initialStatus) {
        assertThatThrownBy(() -> newShipment(initialStatus, null))
                .isInstanceOf(ShipmentModificationException.class)
                .hasMessage("Shipment cannot be created with status " + initialStatus);
    }

    @Test
    void shouldRejectCreatingShipmentWithoutRequiredData() {
        assertThatThrownBy(() -> this.shipmentFactory.create(null, party("Jan"), party("Anna"), TRACKING_NUMBER,
                ShipmentStatus.CREATED, null, null, null, null, null, null, null, null, null, null, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> this.shipmentFactory.create(SHIPMENT_ID, null, party("Anna"), TRACKING_NUMBER,
                ShipmentStatus.CREATED, null, null, null, null, null, null, null, null, null, null, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> this.shipmentFactory.create(SHIPMENT_ID, party("Jan"), null, TRACKING_NUMBER,
                ShipmentStatus.CREATED, null, null, null, null, null, null, null, null, null, null, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> this.shipmentFactory.create(SHIPMENT_ID, party("Jan"), party("Anna"), null,
                ShipmentStatus.CREATED, null, null, null, null, null, null, null, null, null, null, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectPricedShipmentWithoutQuote() {
        assertThatThrownBy(() -> newShipment(ShipmentStatus.CREATED, new PricedShipment(null, PRICE)))
                .isInstanceOf(ShipmentModificationException.class);
    }

    @Test
    void shouldCreateSplitParentReferencingChildWithoutPayment() {
        final Shipment child = newShipment(ShipmentStatus.CREATED, new PricedShipment(PRICE_QUOTE_ID, PRICE));
        child.markAsPaid();

        final Shipment parent = this.shipmentFactory.createSplitParent(child, RELATED_SHIPMENT_ID,
                new TrackingNumber("MGR-PARENT"), ShipmentStatus.CREATED);

        assertThat(parent).isNotSameAs(child);
        assertThat(parent.getShipmentId()).isEqualTo(RELATED_SHIPMENT_ID);
        assertThat(parent.getShipmentRelatedId()).isEqualTo(child.getShipmentId());
        assertThat(parent.getPaymentState()).isEqualTo(PaymentState.NOT_REQUIRED);
        assertThat(parent.getPriceQuoteId()).isNull();
        assertThat(parent.getLocked()).isFalse();
        assertThat(parent.getVersion()).isNull();
    }

    @Test
    void shouldRestorePersistedStateWithoutChangingIt() {
        final LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 10, 0);
        final LocalDateTime updatedAt = LocalDateTime.of(2026, 1, 2, 10, 0);
        final LocalDateTime cancelledAt = LocalDateTime.of(2026, 1, 3, 10, 0);
        final ExternalId<UUID> externalId = ExternalId.randomUUID();

        final Shipment shipment = Shipment.rehydrate(SHIPMENT_ID, party("Jan"), party("Anna"),
                ShipmentStatus.CANCELED, ShipmentType.PARENT, null, PRICE, createdAt, updatedAt, true, true,
                ShipmentPriority.HIGH, TRACKING_NUMBER, externalId, null, cancelledAt,
                CancellationReason.CUSTOMER_REQUEST, null, null, null, null, null, ShipmentServiceLevel.EXPRESS,
                PackagingType.BOX, ShipmentSource.EXTERNAL, PaymentState.PAID, PRICE_QUOTE_ID, null, false, 7L);

        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.CANCELED);
        assertThat(shipment.getCreatedAt()).isEqualTo(createdAt);
        assertThat(shipment.getUpdatedAt()).isEqualTo(updatedAt);
        assertThat(shipment.getCancelledAt()).isEqualTo(cancelledAt);
        assertThat(shipment.getCancellationReason()).isEqualTo(CancellationReason.CUSTOMER_REQUEST);
        assertThat(shipment.getExternalShipmentId()).isEqualTo(externalId);
        assertThat(shipment.getLocked()).isTrue();
        assertThat(shipment.getSignatureRequired()).isTrue();
        assertThat(shipment.getSource()).isEqualTo(ShipmentSource.EXTERNAL);
        assertThat(shipment.getPaymentState()).isEqualTo(PaymentState.PAID);
        assertThat(shipment.getVersion()).isEqualTo(7L);
    }

    @Test
    void shouldRejectRestoringChildShipmentWithoutRelatedShipment() {
        assertThatThrownBy(() -> ShipmentFixture.builder().shipmentType(ShipmentType.CHILD).build())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldRejectRestoringShipmentRelatedToItself() {
        assertThatThrownBy(() -> ShipmentFixture.builder().shipmentRelatedId(SHIPMENT_ID).build())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldRejectRestoringShipmentWithoutIdentityOrStatus() {
        assertThatThrownBy(() -> ShipmentFixture.builder().shipmentId(null).build())
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> ShipmentFixture.builder().shipmentStatus(null).build())
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldBehaveAsActiveShipmentAfterRehydration() {
        final Shipment shipment = ShipmentFixture.builder().version(3L).build();

        shipment.notifyAcceptedAtDepartment();

        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.ACCEPTED);
        assertThat(shipment.getAcceptedAt()).isNotNull();
        assertThat(shipment.getVersion()).isEqualTo(3L);
    }

    @Test
    void shouldRejectChangingToChildWithoutParent() {
        final Shipment shipment = ShipmentFixture.builder().build();

        assertThatThrownBy(() -> shipment.changeToChildShipment(null)).isInstanceOf(NullPointerException.class);
        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.PARENT);
    }

    @Test
    void shouldRejectChangingToChildOfItself() {
        final Shipment shipment = ShipmentFixture.builder().build();

        assertThatThrownBy(() -> shipment.changeToChildShipment(SHIPMENT_ID))
                .isInstanceOf(ShipmentModificationException.class);
        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.PARENT);
        assertThat(shipment.getShipmentRelatedId()).isNull();
    }

    @Test
    void shouldIgnoreChangingParentShipmentToParent() {
        final Shipment shipment = ShipmentFixture.builder().build();
        final LocalDateTime updatedAt = shipment.getUpdatedAt();

        shipment.changeToParentShipment();

        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.PARENT);
        assertThat(shipment.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void shouldKeepTypeAndRelationConsistentWhenChangingTypeBackAndForth() {
        final Shipment shipment = ShipmentFixture.builder().build();

        shipment.changeToChildShipment(RELATED_SHIPMENT_ID);
        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.CHILD);
        assertThat(shipment.getShipmentRelatedId()).isEqualTo(RELATED_SHIPMENT_ID);

        shipment.changeToParentShipment();
        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.PARENT);
        assertThat(shipment.getShipmentRelatedId()).isNull();
        assertThat(shipment.getLocked()).isFalse();
    }

    @Test
    void shouldRejectRedirectNotificationWithoutRelatedShipment() {
        final Shipment shipment = ShipmentFixture.builder().build();

        assertThatThrownBy(() -> shipment.notifyRelatedShipmentRedirected(null))
                .isInstanceOf(NullPointerException.class);
        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    void shouldRejectReturnWithoutReturnShipment() {
        final Shipment shipment = ShipmentFixture.builder().shipmentStatus(ShipmentStatus.DELIVERY).locked(true)
                .build();

        assertThatThrownBy(() -> shipment.notifyShipmentReturned(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> shipment.returnAfterIncident(null)).isInstanceOf(NullPointerException.class);
        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.DELIVERY);
    }

    @Test
    void shouldCreateRedirectedShipmentAsNewAggregateAndKeepSourceUnchanged() {
        final Shipment source = ShipmentFixture.builder()
                .sender(party("Jan"))
                .recipient(party("Anna"))
                .acceptedAt(LocalDateTime.of(2026, 1, 1, 12, 0))
                .version(5L)
                .build();
        source.notifyRelatedShipmentRedirected(RELATED_SHIPMENT_ID);
        final ExternalId<UUID> externalId = ExternalId.randomUUID();

        final Shipment redirected = source.redirectToSender(new TrackingNumber("MGR-REDIRECT"), externalId,
                ShipmentWorkflowSettings.defaults());

        assertThat(redirected).isNotSameAs(source);
        assertThat(redirected.getShipmentId()).isEqualTo(RELATED_SHIPMENT_ID);
        assertThat(redirected.getShipmentType()).isEqualTo(ShipmentType.CHILD);
        assertThat(redirected.getShipmentRelatedId()).isEqualTo(SHIPMENT_ID);
        assertThat(redirected.getLocked()).isFalse();
        assertThat(redirected.getAcceptedAt()).isNull();
        assertThat(redirected.getVersion()).isNull();
        assertThat(redirected.getCreatedAt()).isAfter(source.getCreatedAt().minusNanos(1));
        assertThat(redirected.getExternalShipmentId()).isEqualTo(externalId);
        assertThat(redirected.getSender().getFirstName()).isEqualTo("Anna");
        assertThat(redirected.getRecipient().getFirstName()).isEqualTo("Jan");
        assertThat(source.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(source.getShipmentStatus()).isEqualTo(ShipmentStatus.REDIRECT);
        assertThat(source.getShipmentRelatedId()).isEqualTo(RELATED_SHIPMENT_ID);
        assertThat(source.getSender().getFirstName()).isEqualTo("Jan");
        assertThat(source.getVersion()).isEqualTo(5L);
    }

    @Test
    void shouldAllowRedirectedShipmentToBeAcceptedInDepartment() {
        final Shipment source = ShipmentFixture.builder().sender(party("Jan")).recipient(party("Anna")).build();
        source.notifyRelatedShipmentRedirected(RELATED_SHIPMENT_ID);
        final Shipment redirected = source.redirectToSender(new TrackingNumber("MGR-REDIRECT"),
                ExternalId.randomUUID(), ShipmentWorkflowSettings.defaults());

        redirected.notifyAcceptedAtDepartment();

        assertThat(redirected.getShipmentStatus()).isEqualTo(ShipmentStatus.ACCEPTED);
    }

    @Test
    void shouldAllowCancellingRedirectedShipmentWithinWindowCountedFromItsCreation() {
        final Shipment source = ShipmentFixture.builder().sender(party("Jan")).recipient(party("Anna")).build();
        source.notifyRelatedShipmentRedirected(RELATED_SHIPMENT_ID);
        final Shipment redirected = source.redirectToSender(new TrackingNumber("MGR-REDIRECT"),
                ExternalId.randomUUID(), ShipmentWorkflowSettings.defaults());

        redirected.cancel(new ShipmentWorkflowSettings(ShipmentStatus.CREATED, null, false, true, false, 30, null),
                redirected.getCreatedAt().plusMinutes(5));

        assertThat(redirected.getShipmentStatus()).isEqualTo(ShipmentStatus.CANCELED);
    }

    @Test
    void shouldRejectRedirectToSenderOfShipmentThatWasNotRedirected() {
        final Shipment shipment = ShipmentFixture.builder().build();

        assertThatThrownBy(() -> shipment.redirectToSender(new TrackingNumber("MGR-REDIRECT"),
                ExternalId.randomUUID(), ShipmentWorkflowSettings.defaults()))
                .isInstanceOf(ShipmentModificationException.class);
    }

    @Test
    void shouldCreateReturnedShipmentUnderLinkedReturnIdAndKeepSourceUnchanged() {
        final Shipment source = ShipmentFixture.builder().sender(party("Jan")).recipient(party("Anna")).build();
        source.markAsDelivered();
        source.notifyShipmentReturned(RELATED_SHIPMENT_ID);

        final Shipment returned = source.returnToSender(new TrackingNumber("MGR-RETURN"),
                ShipmentWorkflowSettings.defaults(), ExternalId.randomUUID());

        assertThat(returned).isNotSameAs(source);
        assertThat(returned.getShipmentId()).isEqualTo(RELATED_SHIPMENT_ID);
        assertThat(returned.getShipmentStatus()).isEqualTo(ShipmentStatus.CREATED);
        assertThat(returned.getLocked()).isFalse();
        assertThat(returned.getShipmentType()).isEqualTo(ShipmentType.PARENT);
        assertThat(returned.getShipmentRelatedId()).isNull();
        assertThat(source.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(source.getShipmentStatus()).isEqualTo(ShipmentStatus.RETURN);
        assertThat(source.getShipmentType()).isEqualTo(ShipmentType.CHILD);
        assertThat(source.getShipmentRelatedId()).isEqualTo(RELATED_SHIPMENT_ID);
        assertThat(source.getLocked()).isTrue();
    }

    @Test
    void shouldRejectReturnToSenderOfShipmentThatWasNotReturned() {
        final Shipment shipment = ShipmentFixture.builder().build();

        assertThatThrownBy(() -> shipment.returnToSender(new TrackingNumber("MGR-RETURN"),
                ShipmentWorkflowSettings.defaults(), ExternalId.randomUUID()))
                .isInstanceOf(ShipmentModificationException.class);
    }

    @Test
    void shouldPrepareReturnDraftWithoutChangingDeliveredSource() {
        final Shipment source = ShipmentFixture.builder().build();
        source.markAsDelivered();

        final Shipment draft = source.prepareReturnShipmentDraft(RELATED_SHIPMENT_ID, new TrackingNumber("MGR-D"),
                ShipmentWorkflowSettings.defaults(), ExternalId.randomUUID());

        assertThat(draft.getShipmentStatus()).isEqualTo(ShipmentStatus.PLANNED);
        assertThat(source.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(source.getShipmentStatus()).isEqualTo(ShipmentStatus.DELIVERY);
    }

    @Test
    void shouldRejectReturnDraftUnderSourceShipmentId() {
        final Shipment source = ShipmentFixture.builder().build();
        source.markAsDelivered();

        assertThatThrownBy(() -> source.prepareReturnShipmentDraft(SHIPMENT_ID, new TrackingNumber("MGR-D"),
                ShipmentWorkflowSettings.defaults(), ExternalId.randomUUID()))
                .isInstanceOf(ShipmentModificationException.class);
    }

    static Stream<Arguments> transitionsForbiddenForCanceledShipment() {
        return Stream.of(
                Arguments.of("notifyShipmentSent", (Consumer<Shipment>) Shipment::notifyShipmentSent),
                Arguments.of("notifyShipmentRerouted", (Consumer<Shipment>) Shipment::notifyShipmentRerouted),
                Arguments.of("markAsDelivered", (Consumer<Shipment>) Shipment::markAsDelivered),
                Arguments.of("repack", (Consumer<Shipment>) shipment -> shipment.repack(PackagingType.BOX, null, null)),
                Arguments.of("notifyRelatedShipmentRedirected", (Consumer<Shipment>) shipment ->
                        shipment.notifyRelatedShipmentRedirected(RELATED_SHIPMENT_ID)),
                Arguments.of("changeToChildShipment", (Consumer<Shipment>) shipment ->
                        shipment.changeToChildShipment(RELATED_SHIPMENT_ID)),
                Arguments.of("markAsPrepared", (Consumer<Shipment>) Shipment::markAsPrepared),
                Arguments.of("acceptInDepartment", (Consumer<Shipment>) Shipment::notifyAcceptedAtDepartment));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transitionsForbiddenForCanceledShipment")
    void shouldKeepCanceledShipmentUnchanged(final String transitionName, final Consumer<Shipment> transition) {
        final Shipment shipment = ShipmentFixture.builder().build();
        shipment.markAsCanceledWithoutPolicy();

        assertThatThrownBy(() -> transition.accept(shipment)).isInstanceOf(ShipmentModificationException.class);
        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.CANCELED);
        assertThat(shipment.getShipmentType()).isEqualTo(ShipmentType.PARENT);
        assertThat(shipment.getShipmentRelatedId()).isNull();
    }

    @Test
    void shouldKeepOriginalCancellationWhenCanceledAgainWithoutPolicy() {
        final Shipment shipment = ShipmentFixture.builder().build();
        final LocalDateTime firstCancellation = LocalDateTime.of(2026, 1, 1, 10, 0);
        shipment.markAsCanceledWithoutPolicy(CancellationReason.CUSTOMER_REQUEST, firstCancellation);

        shipment.markAsCanceledWithoutPolicy(CancellationReason.OPERATIONAL_REASON, firstCancellation.plusDays(1));

        assertThat(shipment.getCancelledAt()).isEqualTo(firstCancellation);
        assertThat(shipment.getCancellationReason()).isEqualTo(CancellationReason.CUSTOMER_REQUEST);
    }

    @Test
    void shouldRejectPreparingLockedShipment() {
        final Shipment shipment = ShipmentFixture.builder().locked(true).build();

        assertThatThrownBy(shipment::markAsPrepared).isInstanceOf(ShipmentModificationException.class);
        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    void shouldRejectChangingPartiesToMissingValue() {
        final Shipment shipment = ShipmentFixture.builder().sender(party("Jan")).recipient(party("Anna")).build();

        assertThatThrownBy(() -> shipment.changeSender(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> shipment.changeRecipient(null)).isInstanceOf(NullPointerException.class);
        assertThat(shipment.getSender().getFirstName()).isEqualTo("Jan");
        assertThat(shipment.getRecipient().getFirstName()).isEqualTo("Anna");
    }

    @Test
    void shouldTreatMissingLockFlagAsNotFullyDelivered() {
        final Shipment shipment = ShipmentFixture.builder().shipmentStatus(ShipmentStatus.DELIVERY).locked(null)
                .build();

        assertThat(shipment.isFullyDelivered()).isFalse();
    }

    @Test
    void shouldKeepPriceAndCurrencyFromQuoteThroughPaymentAndDerivation() {
        final Shipment shipment = newShipment(ShipmentStatus.CREATED, new PricedShipment(PRICE_QUOTE_ID, PRICE));
        shipment.markAsPaid();
        shipment.markAsDelivered();
        shipment.notifyShipmentReturned(RELATED_SHIPMENT_ID);

        final Shipment returned = shipment.returnToSender(new TrackingNumber("MGR-RETURN"),
                ShipmentWorkflowSettings.defaults(), ExternalId.randomUUID());

        assertThat(shipment.getPrice()).isEqualTo(PRICE);
        assertThat(shipment.getPrice().getCurrency()).isEqualTo(Currency.PLN);
        assertThat(shipment.getPaymentState()).isEqualTo(PaymentState.PAID);
        assertThat(returned.getPrice()).isEqualTo(PRICE);
        assertThat(returned.getPaymentState()).isEqualTo(PaymentState.NOT_REQUIRED);
        assertThat(returned.getPriceQuoteId()).isNull();
    }

    private Shipment newShipment(final ShipmentStatus initialStatus, final PricedShipment pricedShipment) {
        return this.shipmentFactory.create(SHIPMENT_ID, party("Jan"), party("Anna"), TRACKING_NUMBER, initialStatus,
                ShipmentPriority.MEDIUM, ShipmentServiceLevel.STANDARD, PackagingType.BOX, ShipmentSource.WEB,
                null, null, null, null, null, null, pricedShipment);
    }

    private static Party party(final String firstName) {
        return Party.builder()
                .firstName(firstName)
                .lastName("Kowalski")
                .email("test@test.pl")
                .telephoneNumber("123456789")
                .city("Warszawa")
                .street("Prosta 1")
                .postalCode("00-001")
                .countryCode(CountryCode.PL)
                .build();
    }
}
