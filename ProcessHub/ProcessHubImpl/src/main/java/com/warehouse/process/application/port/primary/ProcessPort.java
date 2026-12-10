package com.warehouse.process.application.port.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.application.port.primary.command.ChangeProcessResponseCommand;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RecordCommunicationCommand;
import com.warehouse.process.application.port.primary.command.RecordDeviceValidationCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentRejectionCommand;
import com.warehouse.process.application.port.primary.command.RecordShipmentUpdateCommand;

public interface ProcessPort {

    ProcessId initialize(final InitializeProcessCommand command);

    void changeResponse(final ChangeProcessResponseCommand command);

    void finish(final FinishProcessCommand command);

    void recordShipmentUpdate(final RecordShipmentUpdateCommand command);

    void recordShipmentRejection(final RecordShipmentRejectionCommand command);

    void recordDeviceValidation(final RecordDeviceValidationCommand command);

    void recordCommunication(final RecordCommunicationCommand command);
}
