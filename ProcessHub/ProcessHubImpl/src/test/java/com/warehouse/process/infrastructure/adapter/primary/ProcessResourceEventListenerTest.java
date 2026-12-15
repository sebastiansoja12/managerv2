package com.warehouse.process.infrastructure.adapter.primary;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.command.RegisterServiceExchangeCommand;
import com.warehouse.process.domain.vo.ServiceExchange;
import com.warehouse.process.infrastructure.event.DeliveryCollectCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryCompletionCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryMissedCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryRejectCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryReturnCommunicationEvent;
import com.warehouse.process.infrastructure.event.HandoverTokenVerificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.PalletScanCommunicationEvent;
import com.warehouse.process.infrastructure.event.PalletUnloadCommunicationEvent;
import com.warehouse.process.infrastructure.event.ReturnTokenRedemptionCommunicationEvent;
import com.warehouse.process.infrastructure.event.ReturnTokenValidationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ServiceCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentAcceptanceCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentCollectCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentHandoverCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentOutForDeliveryCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentReturnCommunicationEvent;
import com.warehouse.process.infrastructure.event.SupplierAssignmentCommunicationEvent;
import com.warehouse.process.infrastructure.event.OperatorConfigurationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentIdentificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryInstructionCommunicationEvent;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;

class ProcessResourceEventListenerTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());
    private static final ServiceType SOURCE = ServiceType.DELIVERY_OPERATION;
    private static final ServiceType TARGET = ServiceType.SHIPMENT_MANAGEMENT;
    private static final ProcessType PROCESS_TYPE = ProcessType.RETURN;
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 13, 10, 0);
    private static final RegisterServiceExchangeCommand COMMAND = new RegisterServiceExchangeCommand(PROCESS_ID,
            new ServiceExchange(SOURCE, TARGET, PROCESS_TYPE, "request", "response", "fault"));

    private final ProcessPort processPort = mock(ProcessPort.class);
    private final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();

    @BeforeEach
    void setUp() {
        context.registerBean(ProcessPort.class, () -> processPort);
        context.registerBean(CurrentOperatorService.class, () -> mock(CurrentOperatorService.class));
        context.register(ProcessResourceEventListener.class);
        context.refresh();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @ParameterizedTest
    @MethodSource("communicationEvents")
    void shouldRegisterCommunicationOnceWithDedicatedMethod(final ServiceCommunicationEvent event,
                                                            final Consumer<ProcessPort> registration) {
        context.publishEvent(event);

        registration.accept(verify(processPort));
        verifyNoMoreInteractions(processPort);
    }

    private static Stream<Arguments> communicationEvents() {
        return Stream.of(
                arguments(new PalletScanCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerPalletScan(COMMAND)),
                arguments(new PalletUnloadCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerPalletUnload(COMMAND)),
                arguments(new DeliveryReturnCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerDeliveryReturn(COMMAND)),
                arguments(new DeliveryRejectCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerDeliveryRejection(COMMAND)),
                arguments(new DeliveryMissedCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerDeliveryMiss(COMMAND)),
                arguments(new DeliveryCollectCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerDeliveryCollect(COMMAND)),
                arguments(new DeliveryCompletionCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerDeliveryCompletion(COMMAND)),
                arguments(new SupplierAssignmentCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerSupplierAssignment(COMMAND)),
                arguments(new SupplierConfigurationCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerSupplierConfiguration(COMMAND)),
                arguments(new OperatorConfigurationCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerOperatorConfiguration(COMMAND)),
                arguments(new ShipmentIdentificationCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerShipmentIdentification(COMMAND)),
                arguments(new DeliveryInstructionCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerDeliveryInstruction(COMMAND)),
                arguments(new ShipmentAcceptanceCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerShipmentAcceptance(COMMAND)),
                arguments(new ShipmentOutForDeliveryCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerShipmentOutForDelivery(COMMAND)),
                arguments(new ShipmentCollectCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerShipmentCollect(COMMAND)),
                arguments(new ShipmentHandoverCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerShipmentHandover(COMMAND)),
                arguments(new HandoverTokenVerificationCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerHandoverTokenVerification(COMMAND)),
                arguments(new ReturnTokenValidationCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerReturnTokenValidation(COMMAND)),
                arguments(new ReturnTokenRedemptionCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerReturnTokenRedemption(COMMAND)),
                arguments(new ShipmentReturnCommunicationEvent(PROCESS_ID, SOURCE, TARGET, PROCESS_TYPE, CREATED_AT,
                                "request", "response", "fault"),
                        (Consumer<ProcessPort>) port -> port.registerShipmentReturn(COMMAND)));
    }
}
