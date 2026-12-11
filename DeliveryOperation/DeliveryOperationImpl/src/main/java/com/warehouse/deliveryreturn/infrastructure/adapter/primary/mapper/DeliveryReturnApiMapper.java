package com.warehouse.deliveryreturn.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.DeviceIdDto;
import com.warehouse.delivery.dto.DeviceInformationDto;
import com.warehouse.delivery.dto.DeviceTypeDto;
import com.warehouse.delivery.dto.DeviceUserTypeDto;
import com.warehouse.delivery.dto.SupplierCodeDto;
import com.warehouse.delivery.dto.UsernameDto;
import com.warehouse.delivery.dto.VersionDto;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponse;
import com.warehouse.deliveryreturn.domain.vo.ReturnCourier;
import com.warehouse.deliveryreturn.domain.vo.ReturnItemDetails;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponseDetails;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnDetailsDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnRequestDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDetailsDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ProcessIdDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ReturnTokenDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ShipmentIdDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.UpdateStatusDto;
import com.warehouse.terminal.DeviceInformation;
import com.warehouse.terminal.DeviceUserType;

public class DeliveryReturnApiMapper {

    public DeliveryReturnRequest map(final DeliveryReturnRequestDto deliveryReturnRequest) {
        return new DeliveryReturnRequest(
                new ProcessId(deliveryReturnRequest.getProcessId().getProcessId()),
                ProcessType.valueOf(deliveryReturnRequest.getProcessType().name()),
                map(deliveryReturnRequest.getDeviceInformation()),
                deliveryReturnRequest.getDeliveryReturnDetails() == null
                        ? List.of()
                        : deliveryReturnRequest.getDeliveryReturnDetails().stream().map(this::map).toList());
    }

    public DeliveryReturnResponseDto map(final DeliveryReturnResponse deliveryReturnResponse) {
        return new DeliveryReturnResponseDto(deliveryReturnResponse.deliveryReturnResponseDetails().stream()
                .map(details -> map(deliveryReturnResponse.processId(), details))
                .toList(), map(deliveryReturnResponse.deviceInformation()));
    }

    private DeviceInformation map(final DeviceInformationDto deviceInformation) {
        return deviceInformation == null ? null : DeviceInformation.builder()
                .deviceId(new DeviceId(deviceInformation.deviceId().value()))
                .departmentCode(new DepartmentCode(deviceInformation.departmentCode().value()))
                .version(deviceInformation.version().value())
                .username(deviceInformation.username().value())
                .deviceUserType(deviceInformation.deviceUserType() == null
                        ? null
                        : DeviceUserType.valueOf(deviceInformation.deviceUserType().name()))
                .deviceType(deviceInformation.deviceType() == null
                        ? null
                        : DeviceType.valueOf(deviceInformation.deviceType().name()))
                .build();
    }

    private DeviceInformationDto map(final DeviceInformation deviceInformation) {
        return deviceInformation == null ? null : new DeviceInformationDto(
                new DeviceIdDto(deviceInformation.getDeviceId().value()),
                new DepartmentCodeDto(deviceInformation.getDepartmentCode().value()),
                new VersionDto(deviceInformation.getVersion()),
                new UsernameDto(deviceInformation.getUsername()),
                deviceInformation.getDeviceUserType() == null
                        ? null
                        : DeviceUserTypeDto.valueOf(deviceInformation.getDeviceUserType().name()),
                deviceInformation.getDeviceType() == null
                        ? null
                        : DeviceTypeDto.valueOf(deviceInformation.getDeviceType().name()));
    }

    private ReturnItemDetails map(final DeliveryReturnDetailsDto deliveryReturnDetails) {
        return new ReturnItemDetails(
                deliveryReturnDetails.getTrackingNumber(),
                DeliveryStatus.valueOf(deliveryReturnDetails.getDeliveryStatus().name()),
                new ReturnCourier(
                        new DepartmentCode(deliveryReturnDetails.getDepartmentCode().value()),
                        new SupplierCode(deliveryReturnDetails.getSupplierCode().value())),
                deliveryReturnDetails.getReturnToken() == null
                        ? null
                        : new ReturnToken(deliveryReturnDetails.getReturnToken().value()));
    }

    private DeliveryReturnResponseDetailsDto map(final ProcessId processId, final DeliveryReturnResponseDetails responseDetails) {
        final ReturnItemDetails details = responseDetails.details();
        final ShipmentReturnResult returnResult = responseDetails.returnResult();
        final ShipmentIdDto shipmentId = map(responseDetails.shipmentId());
        return new DeliveryReturnResponseDetailsDto(
                new ProcessIdDto(processId.value(), shipmentId),
                shipmentId,
                new DepartmentCodeDto(details.courier().departmentCode().value()),
                new SupplierCodeDto(details.courier().supplierCode().value()),
                DeliveryStatusDto.valueOf(details.deliveryStatus().name()),
                details.returnToken() == null ? null : new ReturnTokenDto(details.returnToken().value()),
                returnResult.returned() ? UpdateStatusDto.OK : UpdateStatusDto.NOT_OK,
                returnResult.errorMessage(),
                details.trackingNumber(),
                map(returnResult.newShipmentId()),
                returnResult.newTrackingNumber());
    }

    private ShipmentIdDto map(final ShipmentId shipmentId) {
        return shipmentId == null ? null : new ShipmentIdDto(shipmentId.getValue());
    }
}
