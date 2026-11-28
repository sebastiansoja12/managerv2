package com.warehouse.returning.infrastructure.adapter.secondary;

import com.warehouse.returning.domain.enumeration.ErrorCode;
import com.warehouse.returning.domain.enumeration.ResponseStatus;
import com.warehouse.returning.domain.helper.Result;
import com.warehouse.returning.domain.port.secondary.ShipmentValidatorServicePort;
import com.warehouse.returning.domain.vo.ShipmentId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ShipmentValidatorServiceAdapter implements ShipmentValidatorServicePort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentValidatorServiceAdapter.class);

    @Override
    public Result<ResponseStatus, ErrorCode> validateShipments(final List<ShipmentId> shipmentId) {
        return null;
    }
}
