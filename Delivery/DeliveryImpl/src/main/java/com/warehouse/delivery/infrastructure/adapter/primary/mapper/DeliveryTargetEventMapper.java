package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryHandoverReceiptDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDerivedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetRegisteredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsUnloadedIntegrationEvent;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.HandoverReceipt;

public class DeliveryTargetEventMapper {

    public CreateDeliveryCommand map(final DeliveryTargetRegisteredIntegrationEvent event) {
        return create(event, event.route(), event.signatureRequired());
    }

    public CreateDeliveryCommand map(final DeliveryTargetsConsolidatedIntegrationEvent event) {
        return create(event, event.route(), false);
    }

    public DeriveDeliveryCommand map(final DeliveryTargetDerivedIntegrationEvent event) {
        return new DeriveDeliveryCommand(map(event.target()), map(event.source()),
                event.derivationType(), null, event.signatureRequired(),
                event.userId(), event.reportedAt());
    }

    public DeliveryTarget map(final DeliveryTargetDto target) {
        return new DeliveryTarget(target.type(), target.id());
    }

    public List<DeliveryTarget> map(final List<DeliveryTargetDto> targets) {
        return targets.stream().map(this::map).toList();
    }

    public DeliveryStepContext mapContext(final DeliveryTargetCollectedIntegrationEvent event) {
        return context(event, new DeliveryCarrier(event.supplierId(), event.vehicleId()));
    }

    public DeliveryStepContext mapContext(final DeliveryTargetAcceptedIntegrationEvent event) {
        return context(event, courier(event.supplierId(), event.vehicleId()));
    }

    public DeliveryStepContext mapContext(final DeliveryTargetsUnloadedIntegrationEvent event) {
        return context(event, courier(event.supplierId(), event.vehicleId()));
    }

    public DeliveryStepContext mapContext(final DeliveryTargetIntegrationEvent event) {
        return context(event, null);
    }

    public HandoverReceipt map(final DeliveryHandoverReceiptDto handoverReceipt) {
        return handoverReceipt == null ? null : new HandoverReceipt(handoverReceipt.handoverPlace(),
                handoverReceipt.receivedBy(), handoverReceipt.note());
    }

    private DeliveryCarrier courier(final SupplierId supplierId, final VehicleId vehicleId) {
        return supplierId == null ? null : new DeliveryCarrier(supplierId, vehicleId);
    }

    private DeliveryStepContext context(final DeliveryTargetIntegrationEvent event,
                                        final DeliveryCarrier carrier) {
        return new DeliveryStepContext(event.userId(), carrier,
                LocalDateTime.ofInstant(event.reportedAt(), ZoneId.systemDefault()));
    }

    private CreateDeliveryCommand create(final DeliveryTargetIntegrationEvent event, final DeliveryRouteDto route,
                                         final boolean signatureRequired) {
        return new CreateDeliveryCommand(map(event.target()),
                new DeliveryOrigin(route.originDepartmentId(), route.pickupMethod(), route.originPickupPointId()),
                new DeliveryDestination(route.destinationDepartmentId(), route.deliveryMethod(),
                        route.destinationPickupPointId()),
                null, new DeliveryConditions(signatureRequired, null, null), event.userId(),
                event.reportedAt());
    }
}
