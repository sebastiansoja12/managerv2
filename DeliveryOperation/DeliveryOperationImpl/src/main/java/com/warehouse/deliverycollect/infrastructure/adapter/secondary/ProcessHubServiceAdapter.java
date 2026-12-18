package com.warehouse.deliverycollect.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverycollect.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.ShipmentCollectCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class ProcessHubServiceAdapter implements ProcessHubServicePort {

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public ProcessHubServiceAdapter(final ProcessHubEventPublisher processHubEventPublisher,
                                    final ObjectConvertToStringService objectConvertToStringService) {
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public void registerCollectRejection(final ProcessId processId, final CollectDetail collectDetail,
                                         final CollectFailureReason failureReason) {
        processHubEventPublisher.publish(new ShipmentCollectCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.DELIVERY_OPERATION,
                ProcessType.COLLECT,
                ServiceCall.recorded(Instant.now(), objectConvertToStringService.convertToString(collectDetail), null,
                        failureReason.message())));
    }
}
