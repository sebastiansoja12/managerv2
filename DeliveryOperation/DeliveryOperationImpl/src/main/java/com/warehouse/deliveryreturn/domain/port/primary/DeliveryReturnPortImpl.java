package com.warehouse.deliveryreturn.domain.port.primary;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;

import com.warehouse.deliveryreturn.domain.exception.DeliveryRequestException;
import com.warehouse.deliveryreturn.domain.exception.DeliveryReturnDetailsException;
import com.warehouse.deliveryreturn.domain.exception.WrongProcessTypeException;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnDetails;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.deliveryreturn.domain.port.secondary.ReturnShipmentServicePort;
import com.warehouse.deliveryreturn.domain.service.DeliveryReturnService;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.deliveryreturn.domain.vo.*;
import com.warehouse.terminal.DeviceInformation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.warehouse.deliveryreturn.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliveryreturn.domain.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.commonassets.identificator.TrackingNumber;
import java.util.Map;
import com.warehouse.commonassets.identificator.ShipmentId;

public class DeliveryReturnPortImpl implements DeliveryReturnPort {

    private static final Logger log = LoggerFactory.getLogger(DeliveryReturnPortImpl.class);

    private final DeliveryReturnService deliveryReturnService;

    private final ReturnTokenServicePort returnTokenServicePort;

    private final ReturnShipmentServicePort returnShipmentServicePort;
    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort;

    public DeliveryReturnPortImpl(final DeliveryReturnService deliveryReturnService,
                                  final ReturnTokenServicePort returnTokenServicePort,
                                  final ReturnShipmentServicePort returnShipmentServicePort,
                                  final ShipmentIdentificationServicePort shipmentIdentificationServicePort) {
        this.deliveryReturnService = deliveryReturnService;
        this.returnTokenServicePort = returnTokenServicePort;
        this.returnShipmentServicePort = returnShipmentServicePort;
        this.shipmentIdentificationServicePort = shipmentIdentificationServicePort;
    }

    @Override
    public DeliveryReturnResponse deliverReturn(final DeliveryReturnRequest deliveryReturnRequest) {

        validateRequest(deliveryReturnRequest);
        
        if (!deliveryReturnRequest.isReturnProcessType()) {
            logWrongProcessTypeInformation();
            throw new WrongProcessTypeException(403, "Wrong process type");
        }

        deliveryReturnRequest.validateStatuses();

        identifyShipments(deliveryReturnRequest);

        deliveryReturnRequest.rewriteDepartmentCodeFromDevice();

        final Set<DeliveryReturnDetails> deliveryReturnRequests = deliveryReturnRequest.getDeliveryReturnDetails()
                .stream()
                .filter(Objects::nonNull)
                .map(DeliveryReturnDetails::updateDeliveryStatus)
                .collect(Collectors.toSet());

        final DeviceInformation deviceInformation = deliveryReturnRequest.getDeviceInformation();

        final DeliveryReturnResponseDetails invalidTokenResponse =
                validateReturnTokens(deliveryReturnRequest, deliveryReturnRequests);
        if (invalidTokenResponse != null) {
            return DeliveryReturnResponse
                    .builder()
                    .deliveryReturnResponseDetails(List.of(invalidTokenResponse))
                    .deviceInformation(deviceInformation)
                    .build();
        }

        final List<DeliveryReturn> deliveryReturns =
                deliveryReturnService.deliverReturn(deliveryReturnRequests, deviceInformation);

        final Map<Long, TrackingNumber> trackingNumbers = deliveryReturnRequests.stream()
                .collect(Collectors.toMap(detail -> detail.getShipmentId().getValue(), DeliveryReturnDetails::getTrackingNumber,
                        (first, second) -> first));
        final Map<Long, ShipmentId> returnShipmentIds = deliveryReturnRequests.stream()
                .collect(Collectors.toMap(detail -> detail.getShipmentId().getValue(),
                        DeliveryReturnDetails::getReturnShipmentId, (first, second) -> first));

		final List<DeliveryReturnResponseDetails> deliveryReturnResponseDetails = deliveryReturns.stream()
                .map(deliveryReturn -> {
                    final ShipmentReturnResult returnResult = returnShipmentServicePort.returnShipment(
                            deliveryReturnRequest.getProcessId(), new ReturnShipmentIdentity(
                                    new ShipmentId(deliveryReturn.getShipmentId()),
                                    returnShipmentIds.get(deliveryReturn.getShipmentId())));
                    return DeliveryReturnResponseDetails.from(deliveryReturn, returnResult,
                            trackingNumbers.get(deliveryReturn.getShipmentId()));
				}).toList();

		return DeliveryReturnResponse
                .builder()
                .deliveryReturnResponseDetails(deliveryReturnResponseDetails)
                .deviceInformation(deliveryReturnRequest.getDeviceInformation())
                .build();
    }

    private DeliveryReturnResponseDetails validateReturnTokens(final DeliveryReturnRequest request,
                                                               final Set<DeliveryReturnDetails> details) {
        for (final DeliveryReturnDetails detail : details) {
            final ReturnTokenValidationResult validationResult = returnTokenServicePort.validate(
                    new ReturnTokenValidationRequest(
                            request.getProcessId(),
                            detail.getReturnShipmentId(),
                            detail.getReturnToken()));
            if (!validationResult.valid()) {
                return DeliveryReturnResponseDetails.wrongReturnToken(
                        request.getProcessId(),
                        detail.getShipmentId(),
                        detail.getDepartmentCode(),
                        detail.getSupplierCode(),
                        detail.getDeliveryStatus(),
                        detail.getReturnToken(),
                        validationResult.message(),
                        detail.getTrackingNumber());
            }
        }
        return null;
    }

    private void validateRequest(final DeliveryReturnRequest deliveryRequest) {
        if (Objects.isNull(deliveryRequest)) {
            throw new DeliveryRequestException("Delivery return request cannot be null");
        }
        if (CollectionUtils.isEmpty(deliveryRequest.getDeliveryReturnDetails())) {
            throw new DeliveryReturnDetailsException("Delivery return details cannot be null");
        }
    }

    private void logWrongProcessTypeInformation() {
        log.warn("Process type is different than RETURN");
    }

    private void identifyShipments(final DeliveryReturnRequest deliveryReturnRequest) {
        for (final DeliveryReturnDetails detail : deliveryReturnRequest.getDeliveryReturnDetails()) {
            if (detail == null) {
                continue;
            }
            detail.identify(this.shipmentIdentificationServicePort.identifyReturnShipment(detail.getTrackingNumber())
                    .orElseThrow(() -> new ShipmentNotIdentifiedException(detail.getTrackingNumber())));
        }
    }
}
