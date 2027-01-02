package com.warehouse.logisticsassignment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsassignment.application.port.secondary.CourierServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.domain.model.CourierRoster;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CourierRosterLoader {

    private final CourierServicePort courierServicePort;

    private final AwaitingDeliveryServicePort awaitingDeliveryServicePort;

    private final TransactionOperations readOnlyTransaction;

    public CourierRosterLoader(final CourierServicePort courierServicePort,
                               final AwaitingDeliveryServicePort awaitingDeliveryServicePort,
                               final TransactionOperations readOnlyTransaction) {
        this.courierServicePort = courierServicePort;
        this.awaitingDeliveryServicePort = awaitingDeliveryServicePort;
        this.readOnlyTransaction = readOnlyTransaction;
    }

    public CourierRoster load(final DepartmentId departmentId) {
        return this.readOnlyTransaction.execute(status -> {
            final List<Courier> couriers = this.courierServicePort.findCouriers(departmentId);
            final Map<SupplierId, Long> activeDeliveries = couriers.stream()
                    .collect(Collectors.toMap(Courier::supplierId,
                            courier -> this.awaitingDeliveryServicePort.countActiveBySupplier(courier.supplierId()),
                            (first, second) -> first));
            return new CourierRoster(couriers, activeDeliveries);
        });
    }
}
