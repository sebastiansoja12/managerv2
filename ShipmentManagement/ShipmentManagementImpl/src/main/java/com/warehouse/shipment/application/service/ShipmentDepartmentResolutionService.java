package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.PickupPointServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;
import com.warehouse.shipment.domain.vo.conf.ShipmentValidationRules;

import java.util.Optional;

public class ShipmentDepartmentResolutionService {

    private final PickupPointServicePort pickupPointServicePort;
    private final TenantContextProvider tenantContextProvider;
    private final DestinationDepartmentResolver destinationDepartmentResolver;
    private final ShipmentReadModelRepository shipmentReadModelRepository;
    private final DepartmentServicePort departmentServicePort;

    public ShipmentDepartmentResolutionService(final PickupPointServicePort pickupPointServicePort,
                                               final TenantContextProvider tenantContextProvider,
                                               final DestinationDepartmentResolver destinationDepartmentResolver,
                                               final ShipmentReadModelRepository shipmentReadModelRepository,
                                               final DepartmentServicePort departmentServicePort) {
        this.pickupPointServicePort = pickupPointServicePort;
        this.tenantContextProvider = tenantContextProvider;
        this.destinationDepartmentResolver = destinationDepartmentResolver;
        this.shipmentReadModelRepository = shipmentReadModelRepository;
        this.departmentServicePort = departmentServicePort;
    }

    public DepartmentId resolveSameRouteDestinationDepartmentId(final ShipmentId sourceShipmentId,
                                                                final Address derivedRecipientAddress) {
        return inheritActiveDepartment(this.shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)
                .map(ShipmentDeliveryDetails::destinationDepartmentId)
                .orElse(null), derivedRecipientAddress);
    }

    public DepartmentId resolveReversedRouteDestinationDepartmentId(final ShipmentId sourceShipmentId,
                                                                    final Address derivedRecipientAddress) {
        return inheritActiveDepartment(this.shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)
                .map(ShipmentDeliveryDetails::originDepartmentId)
                .orElse(null), derivedRecipientAddress);
    }

    private DepartmentId inheritActiveDepartment(final DepartmentId inheritedDepartmentId,
                                                 final Address derivedRecipientAddress) {
        if (inheritedDepartmentId == null || this.departmentServicePort.isActive(inheritedDepartmentId)) {
            return inheritedDepartmentId;
        }
        return resolveCourierDestinationDepartmentId(derivedRecipientAddress).orElse(null);
    }

    public Result<DepartmentId, ErrorCode> resolveTargetDepartmentId(final ShipmentCreateCommand command,
                                                                     final Address recipientAddress,
                                                                     final ShipmentValidationRules validationRules) {
        if (command.getDeliveryMethod().isPickupPointBased()) {
            return resolvePickupPointDepartmentId(
                    command.getDeliveryPickupPointId(), ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);
        }
        final Result<DepartmentId, ErrorCode> department =
                this.destinationDepartmentResolver.resolve(recipientAddress);
        if (department.isFailure() && (department.getFailure() == ErrorCode.SERVICE_UNAVAILABLE
                || !validationRules.validateAddressData())) {
            return Result.success(null);
        }
        return department;
    }

    public Optional<DepartmentId> resolveCourierDestinationDepartmentId(final Address recipientAddress) {
        final Result<DepartmentId, ErrorCode> department =
                this.destinationDepartmentResolver.resolve(recipientAddress);
        return department.isFailure() ? Optional.empty() : Optional.ofNullable(department.getSuccess());
    }

    public Optional<DepartmentId> resolveChangedDestinationDepartmentId(final Shipment shipment, final Party recipient) {
        if (shipment.recipientAddressMatches(recipient)) {
            return Optional.empty();
        }
        final Result<DepartmentId, ErrorCode> resolved =
                this.destinationDepartmentResolver.resolve(Address.from(recipient));
        final Result<DepartmentId, ErrorCode> department = resolved.isFailure() ? resolved
                : validateDepartmentId(resolved.getSuccess(), ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);
        if (department.isFailure()) {
            throw new ShipmentRequestRejectedException(department.getFailure());
        }
        return Optional.of(department.getSuccess());
    }

    public Result<DepartmentId, ErrorCode> resolveOriginDepartmentId(final ShipmentCreateCommand command) {
        if (command.getPickupMethod().isPickupPointBased()) {
            return resolvePickupPointDepartmentId(command.getPickupPointId(), ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE);
        }
        if (command.getSource() == ShipmentSource.EXTERNAL) {
            return Result.success(null);
        }
        return validateDepartmentId(tenantContextProvider.currentDepartmentId(),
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
