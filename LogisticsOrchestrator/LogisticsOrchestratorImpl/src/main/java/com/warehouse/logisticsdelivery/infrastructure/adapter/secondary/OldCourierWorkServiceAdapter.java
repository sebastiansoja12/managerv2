package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.application.port.secondary.CourierWorkServicePort;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.application.service.CourierWorkCalculator;
import com.warehouse.logisticsdelivery.application.service.CourierWorkReassigner;
import com.warehouse.logisticsdelivery.domain.vo.CourierWorkSummary;

import java.time.LocalDate;
import java.util.List;

public class OldCourierWorkServiceAdapter implements CourierWorkServicePort {

    private final DeliveryReadModelRepository deliveryReadModelRepository;

    private final CourierWorkCalculator courierWorkCalculator;

    private final CourierWorkReassigner courierWorkReassigner;

    public OldCourierWorkServiceAdapter(final DeliveryReadModelRepository deliveryReadModelRepository,
                                        final CourierWorkCalculator courierWorkCalculator,
                                        final CourierWorkReassigner courierWorkReassigner) {
        this.deliveryReadModelRepository = deliveryReadModelRepository;
        this.courierWorkCalculator = courierWorkCalculator;
        this.courierWorkReassigner = courierWorkReassigner;
    }

    @Override
    public List<CourierWorkSummary> summarize(final DepartmentId departmentId, final LocalDate day) {
        return this.courierWorkCalculator.summarize(departmentId, day);
    }

    @Override
    public DeliveryReadPage search(final CourierWorkFilter filter, final SupplierId supplierId, final int page,
                                   final int size) {
        return this.deliveryReadModelRepository.searchCourierWork(filter, supplierId, page, size);
    }

    @Override
    public List<DeliveryId> reassign(final ReassignCourierWorkCommand command) {
        return this.courierWorkReassigner.reassign(command);
    }
}
