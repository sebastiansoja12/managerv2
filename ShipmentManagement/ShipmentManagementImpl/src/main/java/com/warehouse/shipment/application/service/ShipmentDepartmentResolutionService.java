package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.PickupPointServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;

import java.util.Optional;

public class ShipmentDepartmentResolutionService {

    private final PickupPointServicePort pickupPointServicePort;
    private final OperatorContextProvider operatorContextProvider;
    private final DestinationDepartmentResolver destinationDepartmentResolver;
    private final ShipmentReadModelRepository shipmentReadModelRepository;
    private final DepartmentServicePort departmentServicePort;

    public ShipmentDepartmentResolutionService(final PickupPointServicePort pickupPointServicePort,
                                               final OperatorContextProvider operatorContextProvider,
                                               final DestinationDepartmentResolver destinationDepartmentResolver,
                                               final ShipmentReadModelRepository shipmentReadModelRepository,
                                               final DepartmentServicePort departmentServicePort) {
        this.pickupPointServicePort = pickupPointServicePort;
        this.operatorContextProvider = operatorContextProvider;
        this.destinationDepartmentResolver = destinationDepartmentResolver;
        this.shipmentReadModelRepository = shipmentReadModelRepository;
        this.departmentServicePort = departmentServicePort;
    }

    // Split and redirected shipments keep the source route, so the source destination department delivers them.
    public DepartmentId resolveSameRouteDestinationDepartmentId(final ShipmentId sourceShipmentId,
                                                                final Address derivedRecipientAddress) {
        return inheritActiveDepartment(this.shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)
                .map(ShipmentDeliveryDetails::destinationDepartmentId)
                .orElse(null), derivedRecipientAddress);
    }

    // A returned shipment travels the source route backwards, so the source origin department delivers it.
    public DepartmentId resolveReversedRouteDestinationDepartmentId(final ShipmentId sourceShipmentId,
                                                                    final Address derivedRecipientAddress) {
        return inheritActiveDepartment(this.shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)
                .map(ShipmentDeliveryDetails::originDepartmentId)
                .orElse(null), derivedRecipientAddress);
    }

    // An inherited department that was archived or deleted in the meantime cannot deliver anymore,
    // so the delivering department is resolved again from the derived shipment's recipient address.
    private DepartmentId inheritActiveDepartment(final DepartmentId inheritedDepartmentId,
                                                 final Address derivedRecipientAddress) {
        if (inheritedDepartmentId == null || this.departmentServicePort.isActive(inheritedDepartmentId)) {
            return inheritedDepartmentId;
        }
        return resolveCourierDestinationDepartmentId(derivedRecipientAddress).orElse(null);
    }

    public Result<DepartmentId, ErrorCode> resolveTargetDepartmentId(final ShipmentCreateCommand command,
                                                                     final Address recipientAddress) {
        if (command.getDeliveryMethod().isPickupPointBased()) {
            return resolvePickupPointDepartmentId(
                    command.getDeliveryPickupPointId(), ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);
        }
        return Result.success(resolveCourierDestinationDepartmentId(recipientAddress).orElse(null));
    }

    public Optional<DepartmentId> resolveCourierDestinationDepartmentId(final Address recipientAddress) {
        return this.destinationDepartmentResolver.resolve(recipientAddress);
    }

    public Result<DepartmentId, ErrorCode> resolveOriginDepartmentId(final ShipmentCreateCommand command) {
        if (command.getPickupMethod().isPickupPointBased()) {
            return resolvePickupPointDepartmentId(command.getPickupPointId(), ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE);
        }
        if (command.getSource() == ShipmentSource.EXTERNAL) {
            return Result.success(null);
        }
        return validateDepartmentId(operatorContextProvider.currentDepartmentId(),
                ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE);
    }

    private Result<DepartmentId, ErrorCode> resolvePickupPointDepartmentId(
            final PickupPointId pickupPointId, final ErrorCode missingDepartmentError) {
        if (pickupPointId == null) {
            return Result.failure(missingDepartmentError);
        }
        return validateDepartmentId(pickupPointServicePort.findDepartmentId(pickupPointId).orElse(null),
                missingDepartmentError);
    }

    private Result<DepartmentId, ErrorCode> validateDepartmentId(
            final DepartmentId departmentId, final ErrorCode missingDepartmentError) {
        if (departmentId == null || departmentId.getValue() == null) {
            return Result.failure(missingDepartmentError);
        }
        return Result.success(departmentId);
    }
}
