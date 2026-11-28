package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;

public record ShipmentCreation(ShipmentCreateCommand command,
                               Party sender,
                               Party recipient,
                               DepartmentId originDepartmentId,
                               DepartmentId targetDepartmentId,
                               ShipmentServiceLevel serviceLevel,
                               OperatorShipmentConfiguration configuration) {
}
