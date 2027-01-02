package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.DepartmentWorkloadApiService;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentWorkloadServicePort;

class DepartmentWorkloadServiceAdapterTest {

    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);
    private static final DepartmentId TARGET_DEPARTMENT_ID = new DepartmentId(6L);
    private static final LocalDateTime FROM = LocalDateTime.of(2026, 12, 23, 0, 0);

    private final DepartmentWorkloadApiService departmentWorkloadApiService = mock(DepartmentWorkloadApiService.class);
    private final DepartmentWorkloadServicePort departmentWorkloadServicePort =
            new DepartmentWorkloadServiceAdapter(departmentWorkloadApiService);

    @Test
    void shouldReturnCounters() {
        when(departmentWorkloadApiService.countActiveDeliveries(DEPARTMENT_ID)).thenReturn(3L);
        when(departmentWorkloadApiService.countCreatedForDestination(DEPARTMENT_ID, FROM, FROM.plusDays(1)))
                .thenReturn(7L);

        assertThat(departmentWorkloadServicePort.countActiveDeliveries(DEPARTMENT_ID)).isEqualTo(3L);
        assertThat(departmentWorkloadServicePort.countCreatedForDestination(DEPARTMENT_ID, FROM, FROM.plusDays(1)))
                .isEqualTo(7L);
    }

    @Test
    void shouldTransferDeliveriesToTargetDepartment() {
        departmentWorkloadServicePort.transferActiveDeliveries(DEPARTMENT_ID, TARGET_DEPARTMENT_ID);

        verify(departmentWorkloadApiService).transferActiveDeliveries(DEPARTMENT_ID, TARGET_DEPARTMENT_ID);
    }
}
