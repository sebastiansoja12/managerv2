package com.warehouse.deliveryreject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.DeviceIdDto;
import com.warehouse.delivery.dto.DeviceInformationDto;
import com.warehouse.delivery.dto.DeviceTypeDto;
import com.warehouse.delivery.dto.DeviceUserTypeDto;
import com.warehouse.delivery.dto.ProcessTypeDto;
import com.warehouse.delivery.dto.UsernameDto;
import com.warehouse.delivery.dto.VersionDto;
import com.warehouse.deliveryreject.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliveryreject.domain.exception.WrongDeliveryStatusException;
import com.warehouse.deliveryreject.dto.DeliveryRejectDetailsDto;
import com.warehouse.deliveryreject.dto.DeliveryRejectResponseDetailsDto;
import com.warehouse.deliveryreject.dto.RejectReasonDto;
import com.warehouse.deliveryreject.dto.SupplierCodeDto;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.entity.RejectReasonEntity;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ProcessShipmentRejectedEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestItemDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseItemDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.dto.SupplierProfileDto;

class DeliveryRejectServiceTest {

    private static final UUID PROCESS_ID = UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f");
    private static final DeviceInformationDto DEVICE = new DeviceInformationDto(new DeviceIdDto("DEV-1"),
            new DepartmentCodeDto("KT1"), new VersionDto("1.0"), new UsernameDto("courier"),
            DeviceUserTypeDto.SUPPLIER, DeviceTypeDto.TERMINAL);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final DepartmentApiService departmentApiService = mock(DepartmentApiService.class);
    private final SupplierApiService supplierApiService = mock(SupplierApiService.class);
    private final SupplierProfileDto supplierProfile = new SupplierProfileDto(new SupplierId(20L),
            new SupplierCode("SUP-01"), null, null, null, null, false, null);
    private final List<RejectReasonEntity> savedRejects = new ArrayList<>();

    @Mock
    private OperatorFilteredRepository<RejectReasonEntity> rejectReasonRepository;

    private AnnotationConfigApplicationContext context;
    private DeliveryRejectService deliveryRejectService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        context = new AnnotationConfigApplicationContext();
        context.registerBean(ShipmentApiService.class, () -> shipmentApiService);
        context.registerBean(ProcessHubEventPublisher.class, () -> processHubEventPublisher);
        context.registerBean(DepartmentApiService.class, () -> departmentApiService);
        context.registerBean(SupplierApiService.class, () -> supplierApiService);
        context.registerBean(OperatorFilteredRepository.class, () -> rejectReasonRepository);
        context.scan("com.warehouse.deliveryreject");
        context.refresh();
        deliveryRejectService = context.getBean("deliveryRejectService", DeliveryRejectService.class);

        when(departmentApiService.getDepartmentByCode(new DepartmentCode("KT1")))
                .thenReturn(new DepartmentDto(10L, "KT1", null, null, null, null, null));
        when(supplierApiService.findProfileByCode(new SupplierCode("SUP-01"))).thenReturn(Optional.of(supplierProfile));
        doAnswer(invocation -> savedRejects.add(invocation.getArgument(0)))
                .when(rejectReasonRepository).create(any());
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void shouldSaveRejectWithDepartmentOfDeviceAndNotifyShipmentManagement() {
        givenShipment("TRK-1", 1L);
        givenRejectionResult(new ShipmentRejectResponseItemDto(1L, 2L, true, true, null, "TRK-2"));

        final DeliveryRejectResponseDto response = deliveryRejectService.processDeliveryReject(request(detail("TRK-1")));

        assertThat(savedRejects).hasSize(1);
        final RejectReasonEntity saved = savedRejects.getFirst();
        assertThat(saved.getShipmentId()).isEqualTo(new ShipmentId(1L));
        assertThat(saved.getReason()).isEqualTo("Damaged");
        assertThat(saved.getDepartmentId()).isEqualTo(new DepartmentId(10L));
        assertThat(saved.getDeliveryRejectId().value()).isPositive();
        assertThat(saved.getSupplierId()).isEqualTo(new SupplierId(20L));
        assertThat(saved.getDeliveryStatus()).isEqualTo("REJECTED");
        verify(shipmentApiService).rejectShipment(new ShipmentRejectRequestDto(List.of(
                new ShipmentRejectRequestItemDto(1L, "REJECT", "REJECTED", null))));

        assertThat(response.deviceInformation()).isEqualTo(DEVICE);
        final DeliveryRejectResponseDetailsDto details = response.deliveryRejectResponseDetails().getFirst();
        assertThat(details.getShipmentId().value()).isEqualTo(1L);
        assertThat(details.getNewShipmentId().value()).isEqualTo(2L);
        assertThat(details.getTrackingNumber()).isEqualTo(new TrackingNumber("TRK-1"));
        assertThat(details.getNewTrackingNumber()).isEqualTo(new TrackingNumber("TRK-2"));
        assertThat(details.getDepartmentCode()).isEqualTo(new DepartmentCodeDto("KT1"));
        assertThat(details.getSupplierCode().value()).isEqualTo("SUP-01");
        assertThat(details.getRejectReason()).isEqualTo(new RejectReasonDto("Damaged"));
        assertThat(details.getDeliveryStatus()).isEqualTo(DeliveryStatusDto.REJECTED);
        assertThat(details.getSuccess()).isTrue();
        assertThat(details.getErrorMessage()).isNull();
    }

    @Test
    void shouldKeepShipmentWhenRejectionCreatedNoNewOne() {
        givenShipment("TRK-1", 1L);
        givenRejectionResult(new ShipmentRejectResponseItemDto(1L, 1L, true, false, "Already delivered", null));

        final DeliveryRejectResponseDetailsDto details = deliveryRejectService.processDeliveryReject(
                request(detail("TRK-1"))).deliveryRejectResponseDetails().getFirst();

        assertThat(details.getNewShipmentId().value()).isEqualTo(1L);
        assertThat(details.getNewTrackingNumber()).isEqualTo(new TrackingNumber("TRK-1"));
        assertThat(details.getSuccess()).isFalse();
        assertThat(details.getErrorMessage()).isEqualTo("Already delivered");
    }

    @Test
    void shouldReturnRejectWithoutResultWhenShipmentManagementSkippedShipment() {
        givenShipment("TRK-1", 1L);
        givenShipment("TRK-3", 3L);
        givenRejectionResult(new ShipmentRejectResponseItemDto(1L, 2L, true, true, null, "TRK-2"));

        final List<DeliveryRejectResponseDetailsDto> details = deliveryRejectService.processDeliveryReject(
                request(detail("TRK-1"), detail("TRK-3"))).deliveryRejectResponseDetails();

        assertThat(details).hasSize(2);
        final DeliveryRejectResponseDetailsDto skipped = details.getLast();
        assertThat(skipped.getShipmentId().value()).isEqualTo(3L);
        assertThat(skipped.getNewShipmentId().value()).isEqualTo(3L);
        assertThat(skipped.getNewTrackingNumber()).isEqualTo(new TrackingNumber("TRK-3"));
        assertThat(skipped.getSuccess()).isNull();
    }

    @Test
    void shouldPublishProcessLogOfShipmentRejection() {
        givenShipment("TRK-1", 1L);
        givenRejectionResult(new ShipmentRejectResponseItemDto(1L, 2L, true, true, null, "TRK-2"));

        deliveryRejectService.processDeliveryReject(request(detail("TRK-1")));

        final ArgumentCaptor<ProcessShipmentRejectedEvent> event =
                ArgumentCaptor.forClass(ProcessShipmentRejectedEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        assertThat(event.getValue().getProcessLogId()).isEqualTo(new ProcessId(PROCESS_ID));
        assertThat(event.getValue().getRequest()).isEqualTo("{\"shipments\":[{\"shipmentId\":1,"
                + "\"processType\":\"REJECT\",\"deliveryStatus\":\"REJECTED\",\"shipmentStatus\":null}]}");
    }

    @Test
    void shouldSaveNothingWhenOneOfShipmentsHasWrongStatus() {
        final DeliveryRejectRequestDto request = request(detail("TRK-1"), new DeliveryRejectDetailsDto(
                new TrackingNumber("TRK-3"), null, new SupplierCodeDto("SUP-01"), DeliveryStatusDto.DELIVERED,
                new RejectReasonDto("Damaged")));

        assertThatThrownBy(() -> deliveryRejectService.processDeliveryReject(request))
                .isInstanceOf(WrongDeliveryStatusException.class)
                .hasMessage("Wrong delivery status");

        assertThat(savedRejects).isEmpty();
        verify(shipmentApiService, never()).getShipmentTracking(any());
        verify(shipmentApiService, never()).rejectShipment(any());
    }

    @Test
    void shouldSaveNothingWhenOneOfShipmentsIsNotIdentified() {
        givenShipment("TRK-1", 1L);
        final DeliveryRejectRequestDto request = request(detail("TRK-1"), detail("TRK-UNKNOWN"));

        assertThatThrownBy(() -> deliveryRejectService.processDeliveryReject(request))
                .isInstanceOf(ShipmentNotIdentifiedException.class)
                .hasMessage("Shipment with tracking number TRK-UNKNOWN not found");

        assertThat(savedRejects).isEmpty();
        verify(shipmentApiService, never()).rejectShipment(any());
    }

    @Test
    void shouldSaveNothingWhenDepartmentOfDeviceDoesNotExist() {
        givenShipment("TRK-1", 1L);
        when(departmentApiService.getDepartmentByCode(new DepartmentCode("KT1"))).thenReturn(null);
        final DeliveryRejectRequestDto request = request(detail("TRK-1"));

        assertThatThrownBy(() -> deliveryRejectService.processDeliveryReject(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Department not found: KT1");

        assertThat(savedRejects).isEmpty();
        verify(shipmentApiService, never()).rejectShipment(any());
    }

    @Test
    void shouldSaveRejectWithoutSupplierWhenSupplierCodeIsUnknown() {
        givenShipment("TRK-1", 1L);
        givenRejectionResult(new ShipmentRejectResponseItemDto(1L, 2L, true, true, null, "TRK-2"));
        when(supplierApiService.findProfileByCode(new SupplierCode("SUP-01"))).thenReturn(Optional.empty());

        final DeliveryRejectResponseDetailsDto details = deliveryRejectService.processDeliveryReject(
                request(detail("TRK-1"))).deliveryRejectResponseDetails().getFirst();

        assertThat(savedRejects.getFirst().getSupplierId()).isNull();
        assertThat(details.getSupplierCode().value()).isEqualTo("SUP-01");
    }

    @Test
    void shouldSaveRejectWithoutSupplierWhenSupplierCodeIsNotGiven() {
        givenShipment("TRK-1", 1L);
        givenRejectionResult(new ShipmentRejectResponseItemDto(1L, 2L, true, true, null, "TRK-2"));

        deliveryRejectService.processDeliveryReject(request(new DeliveryRejectDetailsDto(new TrackingNumber("TRK-1"),
                null, new SupplierCodeDto(null), DeliveryStatusDto.REJECTED, new RejectReasonDto("Damaged"))));

        assertThat(savedRejects.getFirst().getSupplierId()).isNull();
        verify(supplierApiService, never()).findProfileByCode(any());
    }

    private void givenShipment(final String trackingNumber, final Long shipmentId) {
        when(shipmentApiService.getShipmentTracking(new TrackingNumber(trackingNumber))).thenReturn(
                new ShipmentTrackingDto(new ShipmentId(shipmentId), trackingNumber, ShipmentStatus.DELIVERY, null, null,
                        null, null, List.of()));
    }

    private void givenRejectionResult(final ShipmentRejectResponseItemDto... results) {
        when(shipmentApiService.rejectShipment(any())).thenReturn(new ShipmentRejectResponseDto(List.of(results)));
    }

    private static DeliveryRejectDetailsDto detail(final String trackingNumber) {
        return new DeliveryRejectDetailsDto(new TrackingNumber(trackingNumber), new DepartmentCodeDto("OTHER"),
                new SupplierCodeDto("SUP-01"), DeliveryStatusDto.REJECTED, new RejectReasonDto("Damaged"));
    }

    private static DeliveryRejectRequestDto request(final DeliveryRejectDetailsDto... details) {
        return new DeliveryRejectRequestDto(List.of(details), DEVICE, ProcessTypeDto.REJECT, PROCESS_ID);
    }
}
