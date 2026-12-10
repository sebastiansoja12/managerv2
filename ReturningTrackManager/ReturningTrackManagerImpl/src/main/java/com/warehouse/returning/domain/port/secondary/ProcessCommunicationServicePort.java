package com.warehouse.returning.domain.port.secondary;

import com.warehouse.returning.domain.vo.ProcessId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;

public interface ProcessCommunicationServicePort {

    void recordRedemption(ProcessId processId, ShipmentId shipmentId, ReturnToken returnToken,
                          ReturnTokenValidation validation);
}
