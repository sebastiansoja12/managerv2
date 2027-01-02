package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.warehouse.commonassets.enumeration.ShipmentStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShipmentStatusTransitionTest {

    private static final ShipmentId RELATED_SHIPMENT_ID = new ShipmentId(2L);

    private static final Set<ShipmentStatus> IN_TRANSIT = EnumSet.of(COLLECTED, ACCEPTED, SENT, OUT_FOR_DELIVERY,
            HANDOVER, UNDELIVERABLE, REROUTE);

    private record Operation(String name, Consumer<Shipment> command, ShipmentStatus target,
                             Set<ShipmentStatus> allowedFrom) {
    }

    private static Stream<Operation> operations() {
        return Stream.of(
                new Operation("collect", Shipment::notifyShipmentCollected, COLLECTED,
                        EnumSet.of(PLANNED, CREATED, PREPARED)),
                new Operation("accept in department", Shipment::acceptInDepartment, ACCEPTED,
                        EnumSet.of(CREATED, PREPARED, COLLECTED, ACCEPTED, SENT, REROUTE, OUT_FOR_DELIVERY)),
                new Operation("send", Shipment::notifyShipmentSent, SENT,
                        EnumSet.of(CREATED, PREPARED, COLLECTED, ACCEPTED, SENT, OUT_FOR_DELIVERY)),
                new Operation("send out for delivery", Shipment::sendOutForDelivery, OUT_FOR_DELIVERY,
                        EnumSet.of(ACCEPTED)),
                new Operation("mark undeliverable", Shipment::markAsUndeliverable, UNDELIVERABLE,
                        EnumSet.of(ACCEPTED, SENT, HANDOVER, OUT_FOR_DELIVERY)),
                new Operation("deliver", Shipment::markAsDelivered, DELIVERY, with(IN_TRANSIT, REDIRECT)),
                new Operation("deliver return shipment", Shipment::markReturnShipmentAsDelivered, DELIVERY,
                        with(IN_TRANSIT, REDIRECT, PLANNED, CREATED, PREPARED)),
                new Operation("redirect", shipment -> shipment.notifyRelatedShipmentRedirected(RELATED_SHIPMENT_ID),
                        REDIRECT, IN_TRANSIT),
                new Operation("return after rejection", shipment -> shipment.returnAfterRejection(RELATED_SHIPMENT_ID),
                        RETURN, IN_TRANSIT));
    }

    static Stream<Arguments> allowedTransitions() {
        return operations().flatMap(operation -> operation.allowedFrom().stream()
                .map(status -> Arguments.of(operation.name(), status, operation.command(), operation.target())));
    }

    static Stream<Arguments> forbiddenTransitions() {
        return operations().flatMap(operation -> Arrays.stream(ShipmentStatus.values())
                .filter(status -> !operation.allowedFrom().contains(status))
                .map(status -> Arguments.of(operation.name(), status, operation.command())));
    }

    @ParameterizedTest(name = "{0} from {1}")
    @MethodSource("allowedTransitions")
    void shouldChangeStatusFromAllowedStatus(final String operation, final ShipmentStatus current,
                                             final Consumer<Shipment> command, final ShipmentStatus target) {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(current);

        command.accept(shipment);

        assertThat(shipment.getShipmentStatus()).isEqualTo(target);
    }

    @ParameterizedTest(name = "{0} from {1}")
    @MethodSource("forbiddenTransitions")
    void shouldRejectStatusChangeAndKeepShipmentUntouched(final String operation, final ShipmentStatus current,
                                                          final Consumer<Shipment> command) {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(current);
        final var before = shipment.snapshot();

        assertThatThrownBy(() -> command.accept(shipment)).isInstanceOf(ShipmentModificationException.class);

        assertThat(shipment.snapshot()).isEqualTo(before);
    }

    @ParameterizedTest(name = "from {0}")
    @MethodSource("statusesAfterPickup")
    void shouldNotOfferAnyWayBackToPrepared(final ShipmentStatus current) {
        operations().forEach(operation -> {
            final Shipment shipment = ShipmentFixture.paymentNotRequired(current);
            try {
                operation.command().accept(shipment);
            } catch (final ShipmentModificationException exception) {
                assertThat(shipment.getShipmentStatus()).isEqualTo(current);
            }
            assertThat(shipment.getShipmentStatus()).isNotEqualTo(PREPARED);
        });
        assertThat(Arrays.stream(Shipment.class.getMethods()).map(java.lang.reflect.Method::getName))
                .doesNotContain("markAsPrepared");
    }

    static Stream<ShipmentStatus> statusesAfterPickup() {
        return EnumSet.complementOf(EnumSet.of(PLANNED, CREATED, PREPARED)).stream();
    }

    private static Set<ShipmentStatus> with(final Set<ShipmentStatus> statuses, final ShipmentStatus... additional) {
        final Set<ShipmentStatus> result = EnumSet.copyOf(statuses);
        result.addAll(Arrays.asList(additional));
        return result;
    }
}
