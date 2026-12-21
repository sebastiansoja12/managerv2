package com.warehouse.returning.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ReturnLookupQuery;
import com.warehouse.returning.domain.vo.ReturnLookupResult;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenLookup;
import com.warehouse.returning.domain.vo.ShipmentId;

class ReturnLookupServiceTest {

    private static final OperatorId OPERATOR = new OperatorId(7L);
    private static final DepartmentId DEPARTMENT = new DepartmentId(3L);
    private static final ReturnToken TOKEN = new ReturnToken("123456");
    private static final DeviceId DEVICE_ID = new DeviceId("TL:1");

    private final ReturnTokenServicePort returnTokenServicePort = mock(ReturnTokenServicePort.class);
    private final ReturnRepository returnRepository = mock(ReturnRepository.class);
    private final ReturnLookupService service = new ReturnLookupService(returnTokenServicePort, returnRepository);

    @Test
    void shouldFindReturnByTokenOnly() {
        final ReturnPackage returning = givenReturnFoundByToken(ReturnStatus.CREATED);

        final ReturnLookupResult result = service.lookup(query(null, DEPARTMENT));

        assertThat(result.outcome()).isEqualTo(ReturnLookupOutcome.FOUND);
        assertThat(result.returnPackage()).isSameAs(returning);
    }

    @Test
    void shouldFindProcessingReturn() {
        givenReturnFoundByToken(ReturnStatus.PROCESSING);

        assertThat(service.lookup(query(null, DEPARTMENT)).outcome()).isEqualTo(ReturnLookupOutcome.FOUND);
    }

    @Test
    void shouldFindReturnWhenScannedShipmentMatches() {
        final ReturnPackage returning = givenReturnFoundByToken(ReturnStatus.CREATED);

        final ReturnLookupResult result = service.lookup(query(returning.getShipmentId(), DEPARTMENT));

        assertThat(result.outcome()).isEqualTo(ReturnLookupOutcome.FOUND);
        assertThat(result.returnPackage()).isSameAs(returning);
    }

    @Test
    void shouldHideReturnWhenScannedShipmentDiffers() {
        givenReturnFoundByToken(ReturnStatus.CREATED);

        final ReturnLookupResult result = service.lookup(query(new ShipmentId(8L), DEPARTMENT));

        assertThat(result.outcome()).isEqualTo(ReturnLookupOutcome.NOT_FOUND);
        assertThat(result.returnPackage()).isNull();
    }

    @Test
    void shouldHideReturnAssignedToOtherDepartment() {
        givenReturnFoundByToken(ReturnStatus.CREATED);

        final ReturnLookupResult result = service.lookup(query(null, new DepartmentId(99L)));

        assertThat(result.outcome()).isEqualTo(ReturnLookupOutcome.NOT_FOUND);
        assertThat(result.returnPackage()).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"CANCELLED", "COMPLETED"})
    void shouldHideCancelledReturn(final ReturnStatus status) {
        givenReturnFoundByToken(status);

        final ReturnLookupResult result = service.lookup(query(null, DEPARTMENT));

        assertThat(result.outcome()).isEqualTo(ReturnLookupOutcome.NOT_FOUND);
        assertThat(result.returnPackage()).isNull();
    }

    @Test
    void shouldHideReturnMissingInReturning() {
        when(returnTokenServicePort.lookup(TOKEN, DEVICE_ID))
                .thenReturn(new ReturnTokenLookup(ReturnLookupOutcome.FOUND, ReturnProcessingFixture.RETURN_SHIPMENT_ID));
        when(returnRepository.findLatestByReturnShipmentIdAndOperatorId(ReturnProcessingFixture.RETURN_SHIPMENT_ID,
                OPERATOR)).thenReturn(Optional.empty());

        assertThat(service.lookup(query(null, DEPARTMENT)).outcome()).isEqualTo(ReturnLookupOutcome.NOT_FOUND);
    }

    @Test
    void shouldPassAlreadyCollectedThrough() {
        when(returnTokenServicePort.lookup(TOKEN, DEVICE_ID))
                .thenReturn(new ReturnTokenLookup(ReturnLookupOutcome.ALREADY_COLLECTED, null));

        final ReturnLookupResult result = service.lookup(query(null, DEPARTMENT));

        assertThat(result.outcome()).isEqualTo(ReturnLookupOutcome.ALREADY_COLLECTED);
        assertThat(result.returnPackage()).isNull();
        verifyNoInteractions(returnRepository);
    }

    @ParameterizedTest
    @EnumSource(value = ReturnLookupOutcome.class, names = {"NOT_FOUND", "TOO_MANY_ATTEMPTS", "UNAVAILABLE"})
    void shouldPassOtherFailuresThrough(final ReturnLookupOutcome outcome) {
        when(returnTokenServicePort.lookup(TOKEN, DEVICE_ID)).thenReturn(new ReturnTokenLookup(outcome, null));

        assertThat(service.lookup(query(null, DEPARTMENT)).outcome()).isEqualTo(outcome);
        verifyNoInteractions(returnRepository);
    }

    private ReturnPackage givenReturnFoundByToken(final ReturnStatus status) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(status);
        when(returnTokenServicePort.lookup(TOKEN, DEVICE_ID))
                .thenReturn(new ReturnTokenLookup(ReturnLookupOutcome.FOUND, returning.getReturnShipmentId()));
        when(returnRepository.findLatestByReturnShipmentIdAndOperatorId(returning.getReturnShipmentId(), OPERATOR))
                .thenReturn(Optional.of(returning));
        return returning;
    }

    private ReturnLookupQuery query(final ShipmentId scannedShipmentId, final DepartmentId departmentId) {
        return new ReturnLookupQuery(scannedShipmentId, TOKEN, DEVICE_ID, departmentId, OPERATOR);
    }
}
