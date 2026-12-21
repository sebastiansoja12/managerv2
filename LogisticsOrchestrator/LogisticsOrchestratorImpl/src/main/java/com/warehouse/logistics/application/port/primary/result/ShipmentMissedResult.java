package com.warehouse.logistics.application.port.primary.result;

import java.util.List;

public record ShipmentMissedResult(List<ShipmentMissedDetail> details) {
}
