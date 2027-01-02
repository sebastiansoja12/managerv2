package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.api.CourierAssignmentApiService;
import com.warehouse.delivery.api.exception.DeliveryChangedConcurrentlyException;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingCourierQuery;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper.AssignmentCandidateMapper;

import java.util.List;

public class AwaitingDeliveryServiceAdapter implements AwaitingDeliveryServicePort {

    private final CourierAssignmentApiService courierAssignmentApiService;

    private final AssignmentCandidateMapper mapper;

    public AwaitingDeliveryServiceAdapter(final CourierAssignmentApiService courierAssignmentApiService,
                                          final AssignmentCandidateMapper mapper) {
        this.courierAssignmentApiService = courierAssignmentApiService;
        this.mapper = mapper;
    }

    @Override
    public List<AssignmentCandidate> findAwaitingCourier(final AwaitingCourierQuery query) {
        return this.courierAssignmentApiService.findAwaitingCourier(this.mapper.map(query)).stream()
                .map(this.mapper::map)
                .toList();
    }

    @Override
    public boolean assignCourier(final AssignmentCandidate candidate, final Courier courier) {
        try {
            this.courierAssignmentApiService.assignAwaitingCourier(this.mapper.map(candidate, courier));
            return true;
        } catch (final DeliveryChangedConcurrentlyException exception) {
            return false;
        }
    }

    @Override
    public long countActiveBySupplier(final SupplierId supplierId) {
        return this.courierAssignmentApiService.countActiveDeliveries(supplierId);
    }
}
