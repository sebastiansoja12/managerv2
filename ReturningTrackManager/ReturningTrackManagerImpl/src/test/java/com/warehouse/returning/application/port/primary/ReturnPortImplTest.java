package com.warehouse.returning.application.port.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.returning.ReturnTokenServiceStub;
import com.warehouse.returning.application.service.ReturnProcessingFixture;
import com.warehouse.returning.application.service.ReturnLookupService;
import com.warehouse.returning.application.service.ReturnProcessingService;
import com.warehouse.returning.application.service.ReturnRegistrationService;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnPackageRequest;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.port.secondary.ProcessCommunicationServicePort;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.service.ReturnPackageIdGenerator;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ProcessId;
import com.warehouse.returning.domain.vo.ProcessReturn;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ReturnResponse;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;

class ReturnPortImplTest {

    private static final ShipmentId NEW_SHIPMENT_ID = new ShipmentId(789L);

    private final ReturnRepository returnRepository = mock(ReturnRepository.class);
    private final ReturnPackageIdGenerator returnPackageIdGenerator = mock(ReturnPackageIdGenerator.class);
    private final ReturnProcessingService returnProcessingService = mock(ReturnProcessingService.class);
    private final ReturnTokenServicePort returnTokenServicePort = new ReturnTokenServiceStub();
    private final ReturnRegistrationService returnRegistrationService = mock(ReturnRegistrationService.class);
    private final ProcessCommunicationServicePort processCommunicationServicePort =
            mock(ProcessCommunicationServicePort.class);
    private final ReturnPortImpl returnPort = new ReturnPortImpl(returnRepository, returnPackageIdGenerator, returnProcessingService,
            returnTokenServicePort, returnRegistrationService, processCommunicationServicePort,
            mock(ReturnLookupService.class));

    @Test
    void shouldRecordRedemptionForProcess() {
        final ProcessId processId = new ProcessId(UUID.fromString("6f1c2b8e-3d4a-4f5b-9c6d-7e8f9a0b1c2d"));

        final ReturnTokenValidation validation = returnPort.validateReturnToken(processId, NEW_SHIPMENT_ID,
                ReturnTokenServiceStub.RETURN_TOKEN);

        assertThat(validation).isEqualTo(ReturnTokenValidation.valid(NEW_SHIPMENT_ID));
        verify(processCommunicationServicePort).recordRedemption(processId, NEW_SHIPMENT_ID,
                ReturnTokenServiceStub.RETURN_TOKEN, validation);
    }

    @Test
    void shouldReturnIssuedTokenForNewReturnAndNoneForExistingOne() {
        final ReturnPackage existing = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        when(returnRepository.findByShipmentId(existing.getShipmentId())).thenReturn(existing);
        when(returnPackageIdGenerator.generate()).thenReturn(new ReturnPackageId(1000L));
        when(returnRegistrationService.register(anyList()))
                .thenAnswer(invocation -> returnTokenServicePort.issue(invocation.getArgument(0)));

        final ReturnResponse response = returnPort.process(request(existing.getShipmentId(), NEW_SHIPMENT_ID));

        assertThat(response.processReturn())
                .extracting(ProcessReturn::shipmentId, ProcessReturn::returnToken)
                .containsExactly(
                        tuple(existing.getShipmentId(), null),
                        tuple(NEW_SHIPMENT_ID, ReturnTokenServiceStub.RETURN_TOKEN));
        verify(returnRegistrationService).register(argThat(packages ->
                packages.size() == 1 && packages.getFirst().getShipmentId().equals(NEW_SHIPMENT_ID)));
    }

    @Test
    void shouldPropagateRollbackWhenReturnTokensCannotBeIssued() {
        when(returnPackageIdGenerator.generate()).thenReturn(new ReturnPackageId(1000L));
        when(returnRegistrationService.register(anyList()))
                .thenThrow(new ReturnTokenIssuanceException("Delivery protection unavailable"));
        final ReturnRequest request = request(NEW_SHIPMENT_ID);

        assertThatThrownBy(() -> returnPort.process(request)).isInstanceOf(ReturnTokenIssuanceException.class);
    }

    private ReturnRequest request(final ShipmentId... shipmentIds) {
        return new ReturnRequest(new DepartmentId(1L), new UserId(2L), new OperatorId(7L), List.of(shipmentIds)
                .stream()
                .map(shipmentId -> new ReturnPackageRequest(new DepartmentId(3L), "Damaged parcel", shipmentId,
                        new ShipmentId(shipmentId.value() + 1000L), new UserId(11L), ReasonCode.DAMAGED))
                .toList());
    }
}
