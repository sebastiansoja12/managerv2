package com.warehouse.mcp.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.delivery.*;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.McpDeliveryApiService;
import com.warehouse.delivery.api.dto.*;
import com.warehouse.mcp.domain.exception.McpInvalidRequestException;
import com.warehouse.mcp.domain.vo.DeliveryConditions;
import com.warehouse.mcp.domain.vo.DeliveryDetails;
import com.warehouse.mcp.domain.vo.DeliveryRoute;
import com.warehouse.mcp.domain.vo.DeliveryStep;
import com.warehouse.mcp.infrastructure.adapter.secondary.mapper.DeliveryTargetDetailsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class DeliveryTargetServiceAdapterTest {

    private static final DeliveryId DELIVERY_ID = new DeliveryId("delivery-1");
    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);
    private static final DepartmentId OTHER_DEPARTMENT = new DepartmentId(3L);
    private static final SupplierId COURIER = new SupplierId(11L);
    private static final VehicleId VEHICLE = new VehicleId(22L);
    private static final PickupPointId PICKUP_POINT = PickupPointId.generate();
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 28, 8, 0);
    private static final LocalDateTime ATTEMPTED_AT = LocalDateTime.of(2026, 12, 29, 9, 0);
    private static final LocalDateTime PLANNED_AT = LocalDateTime.of(2026, 12, 30, 12, 0);
    private static final DeliveryTargetDto SHIPMENT = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10");
    private static final DeliveryTargetDto PALLET = new DeliveryTargetDto(DeliveryTargetType.PALLET, "PAL-1");
    private static final DeliveryRouteDto ROUTE = new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null,
            DESTINATION, DeliveryMethod.LOCKER, PICKUP_POINT);
    private static final DeliveryConditionsDto CONDITIONS = new DeliveryConditionsDto(true, "Gate 2", PLANNED_AT);
    private static final DeliveryStepDto CREATED_STEP =
            step(1, DeliveryStepStatus.CREATED, null, null, CREATED_AT, null);
    private static final DeliveryStepDto FAILED_STEP = step(2, DeliveryStepStatus.ATTEMPT_FAILED,
            DeliveryAttemptResult.REJECTED, COURIER, ATTEMPTED_AT, "Damaged");

    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final McpDeliveryApiService mcpDeliveryApiService = mock(McpDeliveryApiService.class);
    private final DeliveryTargetServiceAdapter adapter = new DeliveryTargetServiceAdapter(deliveryApiService,
            mcpDeliveryApiService, new DeliveryTargetDetailsMapper());

    @Test
    void shouldReturnLatestDeliveryOfShipmentUnderPreviousNames() {
        when(deliveryApiService.getLatestDelivery(SHIPMENT))
                .thenReturn(delivery(SHIPMENT, DeliveryStatus.IN_PROGRESS, CREATED_STEP, FAILED_STEP));

        assertThat(adapter.findDeliveryByShipment(new ShipmentId(10L))).isEqualTo(new DeliveryDetails(DELIVERY_ID,
                new ShipmentId(10L), "OUTBOUND", "REJECTED", "MODIFIED", ORIGIN, DESTINATION, "DEPARTMENT", "LOCKER",
                null, PICKUP_POINT.value().toString(), COURIER, VEHICLE, true, "Gate 2", CREATED_AT, PLANNED_AT, null,
                List.of(new DeliveryStep(1, CREATED_AT, "IN_PROGRESS", "DEPOT", null, null, null),
                        new DeliveryStep(2, ATTEMPTED_AT, "FAILED", "REJECTED", COURIER, "Damaged", "REJECTED"))));
    }

    @Test
    void shouldReturnDeliveriesOfPalletWithoutShipment() {
        when(mcpDeliveryApiService.findDeliveries(ORIGIN, null, 0, 20))
                .thenReturn(List.of(delivery(PALLET, DeliveryStatus.CREATED, CREATED_STEP)));

        final List<DeliveryDetails> deliveries = adapter.findDeliveries(ORIGIN, null, 20);

        assertThat(deliveries).hasSize(1);
        assertThat(deliveries.getFirst().shipmentId()).isNull();
        assertThat(deliveries.getFirst().lifecycleStatus()).isEqualTo("CREATED");
        assertThat(deliveries.getFirst().deliveryStatus()).isEqualTo("DEPOT");
    }

    @ParameterizedTest
    @CsvSource({
            "COLLECTED, , DEPOT, IN_PROGRESS",
            "ACCEPTED, , DEPOT, IN_PROGRESS",
            "OUT_FOR_DELIVERY, , DELIVERY, IN_PROGRESS",
            "ATTEMPT_FAILED, RECIPIENT_UNAVAILABLE, UNAVAILABLE, FAILED",
            "ATTEMPT_FAILED, REJECTED, REJECTED, FAILED",
            "UNKNOWN, , UNKNOWN, IN_PROGRESS"})
    void shouldNameStatusOfLastStepAsBefore(final DeliveryStepStatus status, final DeliveryAttemptResult result,
                                            final String deliveryStatus, final String outcome) {
        when(mcpDeliveryApiService.getDelivery(DELIVERY_ID)).thenReturn(delivery(SHIPMENT,
                DeliveryStatus.IN_PROGRESS, CREATED_STEP, step(2, status, result, null, ATTEMPTED_AT, null)));

        final DeliveryDetails delivery = adapter.findDelivery(DELIVERY_ID);

        assertThat(delivery.deliveryStatus()).isEqualTo(deliveryStatus);
        assertThat(delivery.steps().getLast().deliveryStatus()).isEqualTo(deliveryStatus);
        assertThat(delivery.steps().getLast().outcome()).isEqualTo(outcome);
    }

    @Test
    void shouldReturnDeliveredAtOnlyForClosedDelivery() {
        when(mcpDeliveryApiService.getDelivery(DELIVERY_ID))
                .thenReturn(delivery(SHIPMENT, DeliveryStatus.CLOSED, CREATED_STEP,
                        step(2, DeliveryStepStatus.DELIVERED, null, COURIER, ATTEMPTED_AT, null)))
                .thenReturn(delivery(SHIPMENT, DeliveryStatus.CANCELED, CREATED_STEP));

        final DeliveryDetails closed = adapter.findDelivery(DELIVERY_ID);
        final DeliveryDetails canceled = adapter.findDelivery(DELIVERY_ID);

        assertThat(closed.lifecycleStatus()).isEqualTo("COMPLETED");
        assertThat(closed.deliveryStatus()).isEqualTo("DELIVERED");
        assertThat(closed.steps().getLast().outcome()).isEqualTo("SUCCEEDED");
        assertThat(closed.deliveredAt()).isEqualTo(ATTEMPTED_AT);
        assertThat(canceled.lifecycleStatus()).isEqualTo("CANCELED");
        assertThat(canceled.deliveredAt()).isNull();
    }

    @Test
    void shouldAssignUnassignAndCancel() {
        returnDelivery();

        assertThat(adapter.assignCourier(DELIVERY_ID, COURIER, VEHICLE).deliveryId()).isEqualTo(DELIVERY_ID);
        assertThat(adapter.unassignCourier(DELIVERY_ID).deliveryId()).isEqualTo(DELIVERY_ID);
        adapter.cancel(DELIVERY_ID);

        verify(mcpDeliveryApiService).assignCourier(DELIVERY_ID, COURIER, VEHICLE);
        verify(mcpDeliveryApiService).unassignCourier(DELIVERY_ID);
        verify(mcpDeliveryApiService).cancelDelivery(DELIVERY_ID);
    }

    @Test
    void shouldChangeRouteAndKeepMethodAndConditions() {
        returnDelivery();
        final PickupPointId pickupPoint = PickupPointId.generate();

        adapter.changeRoute(DELIVERY_ID, new DeliveryRoute(OTHER_DEPARTMENT, ORIGIN, "LOCKER",
                pickupPoint.value().toString(), PICKUP_POINT.value().toString()));

        verify(mcpDeliveryApiService).changePlan(DELIVERY_ID, new DeliveryPlanDto(
                new DeliveryRouteDto(OTHER_DEPARTMENT, PickupMethod.LOCKER, pickupPoint, ORIGIN,
                        DeliveryMethod.LOCKER, PICKUP_POINT), CONDITIONS));
    }

    @Test
    void shouldChangeConditionsAndKeepRoute() {
        returnDelivery();

        adapter.changeConditions(DELIVERY_ID, new DeliveryConditions("PICKUP_POINT", false, null, null));

        verify(mcpDeliveryApiService).changePlan(DELIVERY_ID, new DeliveryPlanDto(
                new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null, DESTINATION, DeliveryMethod.PICKUP_POINT,
                        PICKUP_POINT), new DeliveryConditionsDto(false, null, null)));
    }

    @Test
    void shouldFindStepByNumber() {
        returnDelivery();

        adapter.commentStep(DELIVERY_ID, 2, "Nobody home");
        adapter.correctStepStatus(DELIVERY_ID, 2, "UNAVAILABLE");

        verify(mcpDeliveryApiService).changeStepComment(DELIVERY_ID, FAILED_STEP.stepId(), "Nobody home");
        verify(mcpDeliveryApiService).correctAttemptResult(DELIVERY_ID, FAILED_STEP.stepId(),
                DeliveryAttemptResult.RECIPIENT_UNAVAILABLE);
    }

    @Test
    void shouldRefuseUnknownStep() {
        returnDelivery();

        assertThatThrownBy(() -> adapter.commentStep(DELIVERY_ID, 3, "Nobody home"))
                .isInstanceOf(McpInvalidRequestException.class)
                .hasMessage("Delivery has no step 3");
    }

    @Test
    void shouldRefuseCorrectionToOtherStatus() {
        assertThatThrownBy(() -> adapter.correctStepStatus(DELIVERY_ID, 2, "DELIVERED"))
                .isInstanceOf(McpInvalidRequestException.class);

        verifyNoInteractions(mcpDeliveryApiService);
    }

    private void returnDelivery() {
        when(mcpDeliveryApiService.getDelivery(DELIVERY_ID))
                .thenReturn(delivery(SHIPMENT, DeliveryStatus.IN_PROGRESS, CREATED_STEP, FAILED_STEP));
    }

    private static DeliveryDto delivery(final DeliveryTargetDto target, final DeliveryStatus status,
                                        final DeliveryStepDto... steps) {
        final boolean finished = status == DeliveryStatus.CLOSED || status == DeliveryStatus.CANCELED;
        return new DeliveryDto(DELIVERY_ID, target, status, null, ROUTE, ORIGIN, COURIER, VEHICLE, CONDITIONS,
                CREATED_AT, finished ? ATTEMPTED_AT : null, List.of(steps));
    }

    private static DeliveryStepDto step(final int stepNumber, final DeliveryStepStatus status,
                                        final DeliveryAttemptResult result, final SupplierId supplierId,
                                        final LocalDateTime occurredAt, final String comment) {
        return new DeliveryStepDto(new DeliveryStepId(UUID.randomUUID()), stepNumber, status, result, occurredAt,
                supplierId, comment);
    }
}
