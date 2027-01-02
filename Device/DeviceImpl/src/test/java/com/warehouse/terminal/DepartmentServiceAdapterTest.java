package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.CoordinatesDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import com.warehouse.terminal.domain.model.Department;
import com.warehouse.terminal.infrastructure.adapter.secondary.DepartmentServiceAdapter;

class DepartmentServiceAdapterTest {

    private final DepartmentApiService departmentApiService = mock(DepartmentApiService.class);

    private final DepartmentServiceAdapter departmentServiceAdapter =
            new DepartmentServiceAdapter(departmentApiService);

    @Test
    void shouldMapDepartment() {
        givenDepartment(33L);

        final Department department = departmentServiceAdapter.getDepartment(DeviceAccessFixture.DEPARTMENT_CODE);

        assertEquals(new DepartmentId(33L), department.departmentId());
        assertEquals(DeviceAccessFixture.DEPARTMENT_CODE, department.departmentCode());
        assertEquals(50.26, department.latitude());
        assertEquals(19.02, department.longitude());
    }

    @Test
    void shouldMapDepartmentWithoutId() {
        givenDepartment(null);

        final Department department = departmentServiceAdapter.getDepartment(DeviceAccessFixture.DEPARTMENT_CODE);

        assertNull(department.departmentId());
    }

    @Test
    void shouldReturnNullForMissingDepartmentWithoutAskingForDetails() {
        when(departmentApiService.checkIfDepartmentExists(DeviceAccessFixture.DEPARTMENT_CODE)).thenReturn(false);

        assertNull(departmentServiceAdapter.getDepartment(DeviceAccessFixture.DEPARTMENT_CODE));

        verify(departmentApiService, never()).getDepartmentByCode(any());
    }

    private void givenDepartment(final Long departmentId) {
        when(departmentApiService.checkIfDepartmentExists(DeviceAccessFixture.DEPARTMENT_CODE)).thenReturn(true);
        when(departmentApiService.getDepartmentByCode(DeviceAccessFixture.DEPARTMENT_CODE)).thenReturn(
                new DepartmentDto(departmentId, DeviceAccessFixture.DEPARTMENT_CODE.value(), null, null, null, null,
                        new CoordinatesDto(50.26, 19.02)));
    }
}
