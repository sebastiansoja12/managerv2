package com.warehouse.logisticsassignment.application.port.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentWorkloadServicePort;
import com.warehouse.logisticsassignment.application.service.DepartmentLoadCalculator;
import com.warehouse.logisticsassignment.domain.service.DepartmentCapacityBalancer;

class DepartmentWorkloadPortImplTest {

    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);
    private static final DepartmentId TARGET_DEPARTMENT_ID = new DepartmentId(8L);

    private final DepartmentWorkloadServicePort departmentWorkloadServicePort =
            mock(DepartmentWorkloadServicePort.class);
    private final DepartmentWorkloadPort departmentWorkloadPort = new DepartmentWorkloadPortImpl(
            departmentWorkloadServicePort, new DepartmentLoadCalculator(departmentWorkloadServicePort,
            mock(DepartmentCapacityServicePort.class), new DepartmentCapacityBalancer(), Clock.systemUTC()));

    @Test
    void shouldTransferActiveDeliveries() {
        departmentWorkloadPort.transferActiveDeliveries(DEPARTMENT_ID, TARGET_DEPARTMENT_ID);

        verify(departmentWorkloadServicePort).transferActiveDeliveries(DEPARTMENT_ID, TARGET_DEPARTMENT_ID);
    }

    @Test
    void shouldCountActiveDeliveries() {
        when(departmentWorkloadServicePort.countActiveDeliveries(DEPARTMENT_ID)).thenReturn(4L);

        assertThat(departmentWorkloadPort.countActiveDeliveries(DEPARTMENT_ID)).isEqualTo(4L);
    }
}
