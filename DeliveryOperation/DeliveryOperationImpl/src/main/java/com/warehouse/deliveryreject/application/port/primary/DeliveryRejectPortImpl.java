package com.warehouse.deliveryreject.application.port.primary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreject.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.deliveryreject.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.deliveryreject.application.port.secondary.DepartmentServicePort;
import com.warehouse.deliveryreject.application.port.secondary.RejectRepository;
import com.warehouse.deliveryreject.application.port.secondary.RejectShipmentServicePort;
import com.warehouse.deliveryreject.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreject.application.port.secondary.SupplierServicePort;
import com.warehouse.deliveryreject.application.service.DeliveryRejectConverterService;
import com.warehouse.deliveryreject.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliveryreject.domain.model.DeliveryReject;
import com.warehouse.deliveryreject.domain.model.DeliveryRejectFactory;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectResponseDetails;
import com.warehouse.deliveryreject.domain.vo.ShipmentRejectRequest;
import com.warehouse.deliveryreject.domain.vo.ShipmentRejectResponse;

public class DeliveryRejectPortImpl implements DeliveryRejectPort {

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort;
    private final DepartmentServicePort departmentServicePort;
    private final SupplierServicePort supplierServicePort;
    private final RejectRepository rejectRepository;
    private final RejectShipmentServicePort rejectShipmentServicePort;
    private final DeliveryRejectFactory deliveryRejectFactory;
    private final DeliveryRejectConverterService deliveryRejectConverterService;

    public DeliveryRejectPortImpl(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
                                  final DepartmentServicePort departmentServicePort,
                                  final SupplierServicePort supplierServicePort,
                                  final RejectRepository rejectRepository,
                                  final RejectShipmentServicePort rejectShipmentServicePort,
                                  final DeliveryRejectFactory deliveryRejectFactory,
                                  final DeliveryRejectConverterService deliveryRejectConverterService) {
        this.shipmentIdentificationServicePort = shipmentIdentificationServicePort;
        this.departmentServicePort = departmentServicePort;
        this.supplierServicePort = supplierServicePort;
        this.rejectRepository = rejectRepository;
        this.rejectShipmentServicePort = rejectShipmentServicePort;
        this.deliveryRejectFactory = deliveryRejectFactory;
        this.deliveryRejectConverterService = deliveryRejectConverterService;
    }

    @Override
    public DeliveryRejectResponse deliverReject(final DeliveryRejectRequest request) {
        request.deliveryRejectDetails().forEach(DeliveryRejectDetails::validateDeliveryStatus);

        final DepartmentCode departmentCode = request.deviceInformation().getDepartmentCode();
        final DepartmentId departmentId = this.departmentServicePort.findIdByCode(departmentCode);
        final List<DeliveryReject> deliveryRejects = new ArrayList<>();
        final Map<ShipmentId, DeliveryRejectDetails> detailsByShipment = new HashMap<>();
        for (final DeliveryRejectDetails details : request.deliveryRejectDetails()) {
            final TrackingNumber trackingNumber = details.trackingNumber();
            final ShipmentId shipmentId = this.shipmentIdentificationServicePort.findShipmentId(trackingNumber)
                    .orElseThrow(() -> new ShipmentNotIdentifiedException(trackingNumber));
            detailsByShipment.putIfAbsent(shipmentId, details);
            final SupplierId supplierId = this.supplierServicePort.findIdByCode(details.supplierCode()).orElse(null);
            deliveryRejects.add(this.deliveryRejectFactory.create(shipmentId, departmentId, supplierId, details));
        }

        deliveryRejects.forEach(this.rejectRepository::create);

        final List<ShipmentRejectRequest> shipmentRejectRequests = deliveryRejects.stream()
                .map(ShipmentRejectRequest::from)
                .toList();
        final Map<ShipmentId, ShipmentRejectResponse> shipmentRejectResponses = this.rejectShipmentServicePort
                .notifyShipmentRejection(shipmentRejectRequests, request.processId())
                .stream()
                .collect(Collectors.toMap(ShipmentRejectResponse::shipmentId, Function.identity()));

        final List<DeliveryRejectResponseDetails> responseDetails = deliveryRejects.stream()
                .map(deliveryReject -> this.deliveryRejectConverterService.convertToDeliveryRejectResponseDetails(
                        deliveryReject,
                        shipmentRejectResponses.get(deliveryReject.shipmentId()),
                        detailsByShipment.get(deliveryReject.shipmentId()),
                        departmentCode))
                .toList();

        return new DeliveryRejectResponse(responseDetails, request.deviceInformation());
    }
}
