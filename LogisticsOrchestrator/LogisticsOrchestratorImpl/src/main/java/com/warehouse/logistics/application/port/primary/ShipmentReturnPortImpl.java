package com.warehouse.logistics.application.port.primary;

import java.util.List;
import java.util.stream.Stream;

import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.service.LogisticsService;
import com.warehouse.logistics.application.service.ShipmentReturnDispatcher;

public class ShipmentReturnPortImpl implements ShipmentReturnPort {

    static final String RETURN_TOKEN_REQUIRED = "Return token is required";

    private final ShipmentReturnDispatcher shipmentReturnDispatcher;

    private final LogisticsService logisticsService;

    public ShipmentReturnPortImpl(final ShipmentReturnDispatcher shipmentReturnDispatcher,
                                  final LogisticsService logisticsService) {
        this.shipmentReturnDispatcher = shipmentReturnDispatcher;
        this.logisticsService = logisticsService;
    }

    @Override
    public ShipmentReturnResult returnShipments(final ShipmentReturnCommand command) {
        final List<ShipmentReturnItem> itemsWithToken = command.items()
                .stream()
                .filter(ShipmentReturnItem::hasReturnToken)
                .toList();
        final List<ShipmentReturnDetail> dispatched = itemsWithToken.isEmpty()
                ? List.of()
                : shipmentReturnDispatcher.dispatch(command.withItems(itemsWithToken)).details();
        final List<ShipmentReturnDetail> rejected = command.items()
                .stream()
                .filter(item -> !item.hasReturnToken())
                .map(item -> ShipmentReturnDetail.failed(item, RETURN_TOKEN_REQUIRED))
                .toList();
        final ShipmentReturnResult result = new ShipmentReturnResult(
                Stream.concat(dispatched.stream(), rejected.stream()).toList());
        logisticsService.save(result.deliveryAttempts());
        return result;
    }
}
