package com.warehouse.deliveryreturn.application.port.primary;

import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponse;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnShipmentServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnTokenServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryreturn.domain.exception.DeliveryRequestException;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturn;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnFactory;

public class DeliveryReturnPortImpl implements DeliveryReturnPort {

    private final DeliveryReturnFactory deliveryReturnFactory;

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort;

    private final SupplierConfigurationServicePort supplierConfigurationServicePort;

    private final ReturnTokenServicePort returnTokenServicePort;

    private final ReturnShipmentServicePort returnShipmentServicePort;

    public DeliveryReturnPortImpl(final DeliveryReturnFactory deliveryReturnFactory,
                                  final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
                                  final SupplierConfigurationServicePort supplierConfigurationServicePort,
                                  final ReturnTokenServicePort returnTokenServicePort,
                                  final ReturnShipmentServicePort returnShipmentServicePort) {
        this.deliveryReturnFactory = deliveryReturnFactory;
        this.shipmentIdentificationServicePort = shipmentIdentificationServicePort;
        this.supplierConfigurationServicePort = supplierConfigurationServicePort;
        this.returnTokenServicePort = returnTokenServicePort;
        this.returnShipmentServicePort = returnShipmentServicePort;
    }

    @Override
    public DeliveryReturnResponse deliverReturn(final DeliveryReturnRequest request) {
        if (request == null) {
            throw new DeliveryRequestException("Delivery return request cannot be null");
        }
        final DeliveryReturn deliveryReturn = deliveryReturnFactory.create(request.processId(), request.processType(),
                request.deviceCourier(), request.items());
        deliveryReturn.identifyShipments(trackingNumber -> shipmentIdentificationServicePort.identify(trackingNumber)
                .flatMap(IdentifiedShipment::returnIdentity));
        deliveryReturn.copyCourierFromDevice(
                supplierConfigurationServicePort.isDepartmentCodeCopiedFromDevice(request.processId()));
        deliveryReturn.verifyTokens(returnTokenServicePort::validate);
        return new DeliveryReturnResponse(request.processId(), request.deviceInformation(),
                deliveryReturn.returnShipments(identity ->
                        returnShipmentServicePort.returnShipment(request.processId(), identity)));
    }
}
