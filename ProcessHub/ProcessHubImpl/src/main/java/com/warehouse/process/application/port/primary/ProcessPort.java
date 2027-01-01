package com.warehouse.process.application.port.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.application.port.primary.command.ChangeProcessResponseCommand;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RegisterDeviceValidationCommand;
import com.warehouse.process.application.port.primary.command.RegisterServiceExchangeCommand;
import com.warehouse.process.application.port.primary.command.RegisterShipmentUpdateCommand;

public interface ProcessPort {

    ProcessId initialize(final InitializeProcessCommand command);

    void changeResponse(final ChangeProcessResponseCommand command);

    void finish(final FinishProcessCommand command);

    void registerShipmentUpdate(final RegisterShipmentUpdateCommand command);

    void registerShipmentRejection(final RegisterServiceExchangeCommand command);

    void registerShipmentReturn(final RegisterServiceExchangeCommand command);

    void registerDeviceValidation(final RegisterDeviceValidationCommand command);

    void registerPalletScan(final RegisterServiceExchangeCommand command);

    void registerPalletUnload(final RegisterServiceExchangeCommand command);

    void registerDeliveryReturn(final RegisterServiceExchangeCommand command);

    void registerDeliveryRejection(final RegisterServiceExchangeCommand command);

    void registerDeliveryMiss(final RegisterServiceExchangeCommand command);

    void registerDeliveryCollect(final RegisterServiceExchangeCommand command);

    void registerDeliveryCompletion(final RegisterServiceExchangeCommand command);

    void registerSupplierAssignment(final RegisterServiceExchangeCommand command);

    void registerSupplierConfiguration(final RegisterServiceExchangeCommand command);

    void registerTenantConfiguration(final RegisterServiceExchangeCommand command);

    void registerShipmentIdentification(final RegisterServiceExchangeCommand command);

    void registerDeliveryInstruction(final RegisterServiceExchangeCommand command);

    void registerDeliveryAttemptNotification(final RegisterServiceExchangeCommand command);

    void registerShipmentAcceptance(final RegisterServiceExchangeCommand command);

    void registerShipmentOutForDelivery(final RegisterServiceExchangeCommand command);

    void registerShipmentCollect(final RegisterServiceExchangeCommand command);

    void registerShipmentHandover(final RegisterServiceExchangeCommand command);

    void registerShipmentHandoverRejection(final RegisterServiceExchangeCommand command);

    void registerHandoverTokenVerification(final RegisterServiceExchangeCommand command);

    void registerReturnTokenValidation(final RegisterServiceExchangeCommand command);

    void registerReturnTokenRedemption(final RegisterServiceExchangeCommand command);
}
