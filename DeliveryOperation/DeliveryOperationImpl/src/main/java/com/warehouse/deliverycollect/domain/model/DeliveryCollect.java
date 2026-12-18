package com.warehouse.deliverycollect.domain.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverycollect.domain.exception.EmptyDeliveryCollectException;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.deliverycollect.domain.vo.CollectResult;

public class DeliveryCollect {

    private final ProcessId processId;

    private final List<CollectDetail> collectDetails;

    public DeliveryCollect(final ProcessId processId, final List<CollectDetail> collectDetails) {
        if (collectDetails == null || collectDetails.isEmpty()) {
            throw new EmptyDeliveryCollectException("Collect request must contain at least one tracking number");
        }
        this.processId = processId;
        this.collectDetails = List.copyOf(collectDetails.stream()
                .collect(Collectors.toMap(CollectDetail::trackingNumber, Function.identity(),
                        CollectDetail::preferScanned, LinkedHashMap::new))
                .values());
    }

    public List<CollectResult> collect(final Function<CollectDetail, CollectResult> shipmentCollector) {
        return collectDetails.stream()
                .map(shipmentCollector)
                .toList();
    }

    public List<CollectDetail> collectDetails() {
        return collectDetails;
    }

    public ProcessId processId() {
        return processId;
    }
}
