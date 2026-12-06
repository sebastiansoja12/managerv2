package com.warehouse.returning.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Optional;
import java.util.Set;

import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.AssignReturnRequestApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnPackageApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.UserIdApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnStatusApi;
import org.springframework.http.ResponseEntity;

import org.junit.jupiter.api.Test;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

class ReturnControllerValidationTest {

    @Test
    void shouldReadLatestReturnForShipmentAndAuthenticatedOperator() {
        final ReturnPort returnPort = mock(ReturnPort.class);
        final CurrentUserService currentUserService = mock(CurrentUserService.class);
        final ReturnController controller = new ReturnController(returnPort, Set.of(), currentUserService);
        final ReturnPackage returnPackage = ReturnLookupFixture.cancelledReturn();
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(7L));
        when(returnPort.findLatestReturn(returnPackage.getShipmentId(), new OperatorId(7L))).thenReturn(Optional.of(returnPackage));

        final ResponseEntity<ReturnPackageApi> response = controller.getByShipmentId(returnPackage.getShipmentId().value());

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().returnPackageId().value()).isEqualTo(9223372036854775001L);
        assertThat(response.getBody().returnStatus()).isEqualTo(ReturnStatusApi.CANCELLED);
        verify(returnPort).findLatestReturn(new ShipmentId(6805406359141427429L), new OperatorId(7L));
    }

    @Test
    void shouldReturnNoContentWhenShipmentHasNoReturn() {
        final ReturnPort returnPort = mock(ReturnPort.class);
        final CurrentUserService currentUserService = mock(CurrentUserService.class);
        final ReturnController controller = new ReturnController(returnPort, Set.of(), currentUserService);
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(7L));
        when(returnPort.findLatestReturn(new ShipmentId(42L), new OperatorId(7L))).thenReturn(Optional.empty());

        final ResponseEntity<ReturnPackageApi> response = controller.getByShipmentId(42L);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void shouldRejectLookupWithoutOperatorContext() {
        final ReturnPort returnPort = mock(ReturnPort.class);
        final CurrentUserService currentUserService = mock(CurrentUserService.class);
        final ReturnController controller = new ReturnController(returnPort, Set.of(), currentUserService);
        when(currentUserService.currentOperatorId())
                .thenThrow(new IllegalArgumentException("Operator ID is required"));

        assertThatThrownBy(() -> controller.getByShipmentId(42L))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Operator ID is required");
        verifyNoInteractions(returnPort);
    }

    @Test
    void shouldDeclareReturnsQueryValidationAtTheControllerBoundary() throws NoSuchMethodException {
        final Method getAll = ReturnController.class.getMethod(
                "getAll", DepartmentId.class, int.class, int.class);
        final Parameter[] parameters = getAll.getParameters();

        assertThat(parameters[0].getAnnotation(NotNull.class)).isNotNull();
        assertThat(parameters[1].getAnnotation(Min.class).value()).isZero();
        assertThat(parameters[2].getAnnotation(Min.class).value()).isEqualTo(1L);
        assertThat(parameters[2].getAnnotation(Max.class).value()).isEqualTo(100L);
    }

    @Test
    void shouldProcessAndCompleteByReturnPackageId() {
        final ReturnPort port = mock(ReturnPort.class);
        final CurrentUserService currentUserService = mock(CurrentUserService.class);
        final ReturnController controller = new ReturnController(port, Set.of(), currentUserService);
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(7L));

        assertThat(controller.startProcessingReturn(123L).getStatusCode().value()).isEqualTo(204);
        assertThat(controller.completeReturn(123L).getStatusCode().value()).isEqualTo(204);
        controller.delete(123L);

        verify(port).startProcessing(new com.warehouse.returning.domain.vo.ReturnPackageId(123L), new OperatorId(7L));
        verify(port).complete(new com.warehouse.returning.domain.vo.ReturnPackageId(123L), new OperatorId(7L));
        verify(port).delete(new com.warehouse.returning.domain.vo.ReturnPackageId(123L), new OperatorId(7L));
        verifyNoMoreInteractions(port);
    }

    @Test
    void shouldAssignReturnToUserWithinAuthenticatedOperator() {
        final ReturnPort port = mock(ReturnPort.class);
        final CurrentUserService currentUserService = mock(CurrentUserService.class);
        final ReturnController controller = new ReturnController(port, Set.of(), currentUserService);
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(7L));

        final ResponseEntity<Void> response = controller.assign(123L,
                new AssignReturnRequestApi(new UserIdApi(42L)));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(port).assign(new com.warehouse.returning.domain.vo.ReturnPackageId(123L), new UserId(42L),
                new OperatorId(7L));
    }

    @Test
    void shouldRejectChangingReturnWithoutOperatorContext() {
        final ReturnPort port = mock(ReturnPort.class);
        final CurrentUserService currentUserService = mock(CurrentUserService.class);
        final ReturnController controller = new ReturnController(port, Set.of(), currentUserService);
        when(currentUserService.currentOperatorId())
                .thenThrow(new IllegalArgumentException("Operator ID is required"));

        assertThatThrownBy(() -> controller.completeReturn(123L))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Operator ID is required");
        assertThatThrownBy(() -> controller.get(123L))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Operator ID is required");
        verifyNoInteractions(port);
    }
}
