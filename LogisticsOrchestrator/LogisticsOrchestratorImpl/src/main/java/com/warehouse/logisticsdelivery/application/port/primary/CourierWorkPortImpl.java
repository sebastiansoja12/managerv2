package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.application.service.CourierWorkCalculator;
import com.warehouse.logisticsdelivery.application.service.CourierWorkReassigner;
import com.warehouse.logisticsdelivery.domain.vo.CourierWorkSummary;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class CourierWorkPortImpl implements CourierWorkPort {

    private final DeliveryReadModelRepository deliveryReadModelRepository;

    private final CourierWorkCalculator courierWorkCalculator;

    private final CourierWorkReassigner courierWorkReassigner;

    private final Clock clock;

    public CourierWorkPortImpl(final DeliveryReadModelRepository deliveryReadModelRepository,
                               final CourierWorkCalculator courierWorkCalculator,
                               final CourierWorkReassigner courierWorkReassigner,
                               final Clock clock) {
        this.deliveryReadModelRepository = deliveryReadModelRepository;
        this.courierWorkCalculator = courierWorkCalculator;
        this.courierWorkReassigner = courierWorkReassigner;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourierWorkSummary> summarize(final DepartmentId departmentId) {
        return this.courierWorkCalculator.summarize(departmentId, LocalDate.now(this.clock));
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryReadPage search(final SearchCourierWorkCommand command) {
        return this.deliveryReadModelRepository.searchCourierWork(
                new CourierWorkFilter(command.departmentId(), command.state(), LocalDate.now(this.clock)),
                command.supplierId(), command.page(), command.size());
    }

    @Override
    @Transactional
    public List<DeliveryId> reassign(final ReassignCourierWorkCommand command) {
        return this.courierWorkReassigner.reassign(command);
    }
}
