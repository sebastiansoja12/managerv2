package com.warehouse.organisationstructure.department.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentReadRepository;
import com.warehouse.organisationstructure.department.domain.enumeration.DepartmentType;
import com.warehouse.organisationstructure.department.domain.model.Department;
import com.warehouse.organisationstructure.department.domain.vo.Address;
import com.warehouse.organisationstructure.department.domain.vo.Coordinates;
import com.warehouse.organisationstructure.department.domain.vo.TaxId;
import com.warehouse.organisationstructure.department.infrastructure.adapter.secondary.entity.DepartmentEntity;
import com.warehouse.organisationstructure.department.infrastructure.adapter.secondary.entity.readmodel.DepartmentReadEntity;
import com.warehouse.organisationstructure.department.infrastructure.adapter.secondary.mapper.DepartmentToEntityMapper;

@ExtendWith(MockitoExtension.class)
class DepartmentRepositoryImplTest {

    @Mock
    private OperatorFilteredRepository<DepartmentEntity> repository;

    @Mock
    private DepartmentReadRepository<DepartmentReadEntity> readRepository;

    @Mock
    private Criteria<DepartmentEntity> criteria;

    @Test
    void shouldFindActiveDepartmentsInDatabase() {
        when(this.repository.createCriteria(DepartmentEntity.class)).thenReturn(this.criteria);
        when(this.criteria.eq("status", DepartmentEntity.Status.ACTIVE)).thenReturn(this.criteria);
        when(this.criteria.list()).thenReturn(List.of(DepartmentToEntityMapper.map(activeDepartment())));

        final List<Department> departments =
                new DepartmentRepositoryImpl(this.repository, this.readRepository).findAllActive();

        assertThat(departments).extracting(Department::getDepartmentCode)
                .containsExactly(new DepartmentCode("KT1"));
        verifyNoInteractions(this.readRepository);
    }

    private Department activeDepartment() {
        return new Department(new DepartmentId(10L), new DepartmentCode("KT1"),
                new Address("Gliwice", "Zwycięstwa 1", "44-100", CountryCode.PL), new TaxId("1234567890"),
                "123456789", "08:00-16:00", "kt1@example.com", DepartmentType.BRANCH, Department.Status.ACTIVE,
                new Coordinates(50.29, 18.67), null, null, null, null, null, null, null);
    }
}
