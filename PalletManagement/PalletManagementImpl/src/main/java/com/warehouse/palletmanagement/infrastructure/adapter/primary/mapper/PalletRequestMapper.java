package com.warehouse.palletmanagement.infrastructure.adapter.primary.mapper;

import java.util.stream.Stream;
import java.util.Map;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.CarrierId;
import com.warehouse.commonassets.identificator.DriverId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.palletmanagement.domain.vo.PalletUpdate;
import com.warehouse.palletmanagement.domain.vo.PalletDimension;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.PalletUpdateRequestApi;
import com.warehouse.palletmanagement.domain.vo.PalletCarrierAssignment;
import com.warehouse.palletmanagement.domain.enumeration.PalletStatus;
import com.warehouse.palletmanagement.domain.enumeration.TransportType;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.PalletCarrierRequestApi;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.PalletStatusRequestApi;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.palletmanagement.application.port.primary.command.AddPalletShipmentsCommand;
import com.warehouse.palletmanagement.domain.vo.PalletDepartmentsChange;
import com.warehouse.commonassets.identificator.PalletId;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.PalletDepartmentsRequestApi;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.PalletShipmentsRequestApi;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.PalletUnloadRequestApi;
import com.warehouse.palletmanagement.api.dto.PalletScanRequestDto;
import com.warehouse.palletmanagement.api.dto.PalletUnloadRequestDto;
import com.warehouse.palletmanagement.application.port.primary.command.CreatePalletCommand;
import com.warehouse.palletmanagement.application.port.primary.command.PalletScanCommand;
import com.warehouse.palletmanagement.application.port.primary.command.PalletUnloadScanCommand;
import com.warehouse.palletmanagement.application.port.primary.command.UnloadPalletCommand;
import com.warehouse.commonassets.identificator.PalletTrackingNumber;
import com.warehouse.palletmanagement.infrastructure.adapter.primary.dto.CreatePalletRequestApi;

import java.util.List;

public class PalletRequestMapper {

    public CreatePalletCommand map(final CreatePalletRequestApi request,
                                   final Map<TrackingNumber, ShipmentId> resolvedShipmentIds) {
        if (request == null || (request.shipmentIds() == null && request.trackingNumbers() == null)) {
            throw new IllegalArgumentException("At least one shipment is required");
        }
        return new CreatePalletCommand(shipmentIds(request.shipmentIds(), request.trackingNumbers(),
                resolvedShipmentIds));
    }

    public AddPalletShipmentsCommand map(final PalletId palletId, final PalletShipmentsRequestApi request,
                                         final Map<TrackingNumber, ShipmentId> resolvedShipmentIds) {
        if (request == null || (request.shipmentIds() == null && request.trackingNumbers() == null)) {
            throw new IllegalArgumentException("At least one shipment is required");
        }
        return new AddPalletShipmentsCommand(palletId, shipmentIds(request.shipmentIds(), request.trackingNumbers(),
                resolvedShipmentIds));
    }

    public UnloadPalletCommand map(final PalletId palletId, final PalletUnloadRequestApi request,
                                   final Map<TrackingNumber, ShipmentId> resolvedShipmentIds) {
        if (request == null) {
            return new UnloadPalletCommand(palletId, List.of(), null);
        }
        return new UnloadPalletCommand(palletId, shipmentIds(request.missingShipmentIds(),
                request.missingTrackingNumbers(), resolvedShipmentIds), supplierCode(request.supplierCode()));
    }

    public List<TrackingNumber> trackingNumbers(final List<String> trackingNumbers) {
        return trackingNumbers == null ? List.of() : trackingNumbers.stream()
                .filter(trackingNumber -> trackingNumber != null && !trackingNumber.isBlank())
                .map(trackingNumber -> new TrackingNumber(trackingNumber.trim()))
                .distinct()
                .toList();
    }

    private SupplierCode supplierCode(final String supplierCode) {
        return supplierCode == null || supplierCode.isBlank() ? null : new SupplierCode(supplierCode.trim());
    }

    private List<ShipmentId> shipmentIds(final List<Long> shipmentIds, final List<String> trackingNumbers,
                                         final Map<TrackingNumber, ShipmentId> resolvedShipmentIds) {
        final List<ShipmentId> byTrackingNumber = trackingNumbers(trackingNumbers).stream()
                .map(trackingNumber -> {
                    final ShipmentId shipmentId = resolvedShipmentIds.get(trackingNumber);
                    if (shipmentId == null) {
                        throw new IllegalArgumentException("Shipment " + trackingNumber.value() + " was not found");
                    }
                    return shipmentId;
                })
                .toList();
        return Stream.concat(shipmentIds == null ? Stream.empty() : shipmentIds.stream().map(ShipmentId::new),
                byTrackingNumber.stream()).distinct().toList();
    }

    public PalletDepartmentsChange map(final PalletDepartmentsRequestApi request) {
        return new PalletDepartmentsChange(
                request.originDepartmentId() == null ? null : new DepartmentId(request.originDepartmentId()),
                request.destinationDepartmentId() == null ? null : new DepartmentId(request.destinationDepartmentId()));
    }

    public PalletScanCommand map(final PalletScanRequestDto request) {
        return new PalletScanCommand(new PalletTrackingNumber(request.trackingNumber()));
    }

    public PalletUnloadScanCommand map(final PalletUnloadRequestDto request) {
        return new PalletUnloadScanCommand(request.trackingNumber(), request.supplierCode());
    }

    public PalletCarrierAssignment map(final PalletCarrierRequestApi request) {
        if (request == null) {
            throw new IllegalArgumentException("Carrier assignment is required");
        }
        return new PalletCarrierAssignment(CarrierId.of(request.carrierId()), transportType(request.transportType()),
                DriverId.of(request.driverId()), trim(request.driverName()), trim(request.driverPhone()),
                request.vehicleId() == null ? null : new VehicleId(request.vehicleId()),
                trim(request.vehicleRegistrationNumber()), trim(request.trailerRegistrationNumber()));
    }

    public PalletUpdate map(final PalletUpdateRequestApi request) {
        if (request == null) {
            throw new IllegalArgumentException("Pallet update is required");
        }
        final boolean anyDimension = request.length() != null || request.width() != null || request.height() != null;
        if (anyDimension && (request.length() == null || request.width() == null || request.height() == null)) {
            throw new IllegalArgumentException("All pallet dimensions are required");
        }
        return new PalletUpdate(trim(request.palletType()), trim(request.handlingPriority()), request.refrigerated(),
                request.mixedDestinationsAllowed(),
                anyDimension ? new PalletDimension(request.length(), request.width(), request.height()) : null,
                trim(request.sealNumber()));
    }

    public PalletStatus map(final PalletStatusRequestApi request) {
        if (request == null || request.palletStatus() == null || request.palletStatus().isBlank()) {
            throw new IllegalArgumentException("Pallet status is required");
        }
        return PalletStatus.valueOf(request.palletStatus().trim());
    }

    private static TransportType transportType(final String value) {
        return value == null || value.isBlank() ? null : TransportType.valueOf(value.trim());
    }

    private static String trim(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
