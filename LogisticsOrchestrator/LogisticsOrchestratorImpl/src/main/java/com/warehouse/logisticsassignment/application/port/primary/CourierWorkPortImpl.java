package com.warehouse.logisticsassignment.application.port.primary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logisticsassignment.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.application.port.secondary.CourierWorkServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class CourierWorkPortImpl implements CourierWorkPort {

    private final CourierWorkServicePort courierWorkServicePort;

    private final ShipmentServicePort shipmentServicePort;

    private final Clock clock;

    public CourierWorkPortImpl(final CourierWorkServicePort courierWorkServicePort,
                               final ShipmentServicePort shipmentServicePort, final Clock clock) {
        this.courierWorkServicePort = courierWorkServicePort;
        this.shipmentServicePort = shipmentServicePort;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourierWorkSummary> summarize(final DepartmentId departmentId) {
        return this.courierWorkServicePort.summarize(departmentId, LocalDate.now(this.clock));
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryReadPage search(final SearchCourierWorkCommand command) {
        return this.courierWorkServicePort.search(
                new CourierWorkFilter(command.departmentId(), command.state(), LocalDate.now(this.clock)),
                command.supplierId(), command.page(), command.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return this.shipmentServicePort.findTrackingNumbers(shipmentIds);
    }

    @Override
    @Transactional
    public List<DeliveryId> reassign(final ReassignCourierWorkCommand command) {
        return this.courierWorkServicePort.reassign(command);
    }
}
