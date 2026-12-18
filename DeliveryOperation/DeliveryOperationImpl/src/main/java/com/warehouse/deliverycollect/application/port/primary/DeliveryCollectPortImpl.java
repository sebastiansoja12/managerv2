package com.warehouse.deliverycollect.application.port.primary;

import com.warehouse.commonassets.helper.Result;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverycollect.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.deliverycollect.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.deliverycollect.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliverycollect.application.port.secondary.ShipmentCollectServicePort;
import com.warehouse.deliverycollect.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;
import com.warehouse.deliverycollect.domain.model.DeliveryCollect;
import com.warehouse.deliverycollect.domain.validator.PickupScanValidator;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.deliverycollect.domain.vo.CollectResult;
import com.warehouse.deliverycollect.domain.vo.PickupRequirements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class DeliveryCollectPortImpl implements DeliveryCollectPort {

    private static final Logger log = LoggerFactory.getLogger(DeliveryCollectPortImpl.class);

    private final ShipmentCollectServicePort shipmentCollectServicePort;

    private final SupplierConfigurationServicePort supplierConfigurationServicePort;

    private final ProcessHubServicePort processHubServicePort;

    private final PickupScanValidator pickupScanValidator;

    public DeliveryCollectPortImpl(final ShipmentCollectServicePort shipmentCollectServicePort,
                                   final SupplierConfigurationServicePort supplierConfigurationServicePort,
                                   final ProcessHubServicePort processHubServicePort,
                                   final PickupScanValidator pickupScanValidator) {
        this.shipmentCollectServicePort = shipmentCollectServicePort;
        this.supplierConfigurationServicePort = supplierConfigurationServicePort;
        this.processHubServicePort = processHubServicePort;
        this.pickupScanValidator = pickupScanValidator;
    }

    @Override
    public DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest) {
        final ProcessId processId = deliveryCollectRequest.processId();
        final PickupRequirements pickupRequirements = supplierConfigurationServicePort.findPickupRequirements(processId);
        final DeliveryCollect deliveryCollect = new DeliveryCollect(processId, deliveryCollectRequest.collectDetails());
        final List<CollectResult> results = deliveryCollect.collect(collectDetail -> {
            final Result<CollectDetail, CollectFailureReason> validation =
                    pickupScanValidator.validate(collectDetail, deliveryCollect, pickupRequirements);
            if (validation.isFailure()) {
                processHubServicePort.registerCollectRejection(processId, collectDetail, validation.getFailure());
                return CollectResult.rejected(collectDetail.trackingNumber(), validation.getFailure());
            }
            if (pickupRequirements.scanRequired() && collectDetail.collectType() == CollectType.UNKNOWN) {
                log.warn("Collect process {}: shipment {} has no identification method, pickup scan not verified",
                        processId.value(), collectDetail.trackingNumber().value());
            }
            return shipmentCollectServicePort.collect(processId, collectDetail.trackingNumber());
        });
        final long collectedCount = results.stream()
                .filter(CollectResult::collected)
                .count();
        log.info("Collect process {} finished: {} of {} shipments collected",
                deliveryCollect.processId().value(), collectedCount, results.size());
        return new DeliveryCollectResponse(results);
    }
}
