package com.warehouse.delivery.application.port.primary;

import java.time.LocalDate;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.command.TransferToCourierCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.service.CourierWorkCalculator;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.CourierWorkSummary;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public class CourierWorkPortImpl implements CourierWorkPort {

    private final DeliveryReadModelRepository deliveryReadModelRepository;

    private final CourierWorkCalculator courierWorkCalculator;

    private final DeliveryFinder deliveryFinder;

    private final DeliveryChangeService deliveryChangeService;

    public CourierWorkPortImpl(final DeliveryReadModelRepository deliveryReadModelRepository,
                               final CourierWorkCalculator courierWorkCalculator,
                               final DeliveryFinder deliveryFinder,
                               final DeliveryChangeService deliveryChangeService) {
        this.deliveryReadModelRepository = deliveryReadModelRepository;
        this.courierWorkCalculator = courierWorkCalculator;
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourierWorkSummary> findCourierWorkSummaries(final DepartmentId departmentId, final LocalDate day) {
        return this.courierWorkCalculator.summarize(departmentId, day);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryReadPage findCourierWork(final SearchCourierWorkCommand command) {
        return this.deliveryReadModelRepository.searchCourierWork(command);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliverySnapshot> findDeliveries(final List<DeliveryId> deliveryIds) {
        return deliveryIds.stream()
                .map(this.deliveryFinder::get)
                .map(Delivery::snapshot)
                .toList();
    }

    @Override
    @Transactional
    public void transferToCourier(final TransferToCourierCommand command) {
        command.deliveryIds().forEach(deliveryId -> this.deliveryChangeService.change(deliveryId,
                delivery -> delivery.transferToCourier(command.currentSupplierId(), command.nextCarrier()),
                DeliveryModified::new));
    }
}
