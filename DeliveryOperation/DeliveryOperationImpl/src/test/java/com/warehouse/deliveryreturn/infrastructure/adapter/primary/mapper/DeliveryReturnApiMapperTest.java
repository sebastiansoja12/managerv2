package com.warehouse.deliveryreturn.infrastructure.adapter.primary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.DeviceIdDto;
import com.warehouse.delivery.dto.DeviceInformationDto;
import com.warehouse.delivery.dto.DeviceTypeDto;
import com.warehouse.delivery.dto.DeviceUserTypeDto;
import com.warehouse.delivery.dto.ProcessTypeDto;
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
import com.warehouse.deliveryreturn.infrastructure.api.dto.UpdateStatusDto;
import com.warehouse.terminal.DeviceInformation;
import com.warehouse.terminal.DeviceUserType;

class DeliveryReturnApiMapperTest {

    private static final UUID PROCESS_ID = UUID.fromString("4f6e2a8c-1b3d-4c5e-9f70-0a1b2c3d4e5f");

    private static final DeviceInformationDto DEVICE = new DeviceInformationDto(new DeviceIdDto("device-1"),
            new DepartmentCodeDto("KT1"), new VersionDto("1"), new UsernameDto("s-soja"),
            DeviceUserTypeDto.SUPPLIER, DeviceTypeDto.TERMINAL);

    private static final DeviceInformation DEVICE_INFORMATION = DeviceInformation.builder()
            .deviceId(new DeviceId("device-1"))
            .departmentCode(new DepartmentCode("KT1"))
            .version("1")
            .username("s-soja")
            .deviceUserType(DeviceUserType.SUPPLIER)
            .deviceType(DeviceType.TERMINAL)
            .build();

    private static final ReturnItemDetails ITEM = new ReturnItemDetails(new TrackingNumber("TN-1"),
            DeliveryStatus.RETURN, new ReturnCourier(new DepartmentCode("KT2"), new SupplierCode("abc")),
            new ReturnToken("123456"));

    private final DeliveryReturnApiMapper mapper = new DeliveryReturnApiMapper();

    @Test
    void shouldMapRequestDtoToRequest() {
        final DeliveryReturnRequest request = mapper.map(request(List.of(new DeliveryReturnDetailsDto(
                new TrackingNumber("TN-1"), DeliveryStatusDto.RETURN, new DepartmentCodeDto("KT2"),
                new SupplierCodeDto("abc"), new ReturnTokenDto("123456")))));

        assertThat(request.processId()).isEqualTo(new ProcessId(PROCESS_ID));
        assertThat(request.processType()).isEqualTo(ProcessType.RETURN);
        assertThat(request.deviceInformation()).isEqualToComparingFieldByField(DEVICE_INFORMATION);
        assertThat(request.deviceCourier())
                .isEqualTo(new ReturnCourier(new DepartmentCode("KT1"), new SupplierCode("s-soja")));
        assertThat(request.items()).containsExactly(ITEM);
    }

    @Test
    void shouldMapMissingDetailsToEmptyItems() {
        assertThat(mapper.map(request(null)).items()).isEmpty();
    }

    @Test
    void shouldMapReturnedItemToOkResponse() {
        final DeliveryReturnResponseDto response = mapper.map(response(
                ShipmentReturnResult.returned(new ShipmentId(77L), new TrackingNumber("TN-77"))));

        final DeliveryReturnResponseDetailsDto details = response.getDeliveryReturnResponseDetails().getFirst();
        assertThat(response.getDeviceInformation()).isEqualTo(DEVICE);
        assertThat(details.getProcessId().getProcessId()).isEqualTo(PROCESS_ID);
        assertThat(details.getShipmentId().value()).isEqualTo(1L);
        assertThat(details.getTrackingNumber()).isEqualTo(new TrackingNumber("TN-1"));
        assertThat(details.getDepartmentCode()).isEqualTo(new DepartmentCodeDto("KT2"));
        assertThat(details.getSupplierCode()).isEqualTo(new SupplierCodeDto("abc"));
        assertThat(details.getDeliveryStatus()).isEqualTo(DeliveryStatusDto.RETURN);
        assertThat(details.getReturnToken().value()).isEqualTo("123456");
        assertThat(details.getUpdateStatus()).isEqualTo(UpdateStatusDto.OK);
        assertThat(details.getNewShipmentId().value()).isEqualTo(77L);
        assertThat(details.getNewTrackingNumber()).isEqualTo(new TrackingNumber("TN-77"));
        assertThat(details.getErrorMessage()).isNull();
    }

    @Test
    void shouldMapFailedItemToNotOkResponse() {
        final DeliveryReturnResponseDetailsDto details = mapper
                .map(response(ShipmentReturnResult.failed("Wrong return token")))
                .getDeliveryReturnResponseDetails().getFirst();

        assertThat(details.getUpdateStatus()).isEqualTo(UpdateStatusDto.NOT_OK);
        assertThat(details.getErrorMessage()).isEqualTo("Wrong return token");
        assertThat(details.getNewShipmentId()).isNull();
    }

    private DeliveryReturnRequestDto request(final List<DeliveryReturnDetailsDto> details) {
        return new DeliveryReturnRequestDto(new ProcessIdDto(PROCESS_ID, null), ProcessTypeDto.RETURN, DEVICE, details);
    }

    private DeliveryReturnResponse response(final ShipmentReturnResult returnResult) {
        return new DeliveryReturnResponse(new ProcessId(PROCESS_ID), DEVICE_INFORMATION,
                List.of(new DeliveryReturnResponseDetails(ITEM, new ShipmentId(1L), returnResult)));
    }
}
