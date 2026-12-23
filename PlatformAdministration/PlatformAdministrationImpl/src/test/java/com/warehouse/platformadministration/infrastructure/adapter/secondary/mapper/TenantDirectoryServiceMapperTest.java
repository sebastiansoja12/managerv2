package com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper;

import com.warehouse.auth.infrastructure.dto.CreateTenantUserApiRequest;
import com.warehouse.auth.infrastructure.dto.TenantIdDto;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.auth.infrastructure.dto.UserIdDto;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.department.api.dto.CreateDepartmentApiRequest;
import com.warehouse.organisationstructure.department.api.dto.DepartmentCodeDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDetailsDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentIdDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentStatusDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentTypeDto;
import com.warehouse.supplier.api.dto.CreateSupplierApiRequest;
import com.warehouse.supplier.api.dto.SupplierCodeDto;
import com.warehouse.supplier.api.dto.SupplierDetailsDto;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantUser;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantDirectoryServiceMapperTest {

    @Test
    void shouldMapUserFromAuthorizationApi() {
        final UserDto userDto = new UserDto(new UserIdDto(5L), "jkowalski", "Jan", "Kowalski", "jan@test.pl",
                "SUPERADMIN", "KT1", "pl", Set.of(), false, new TenantIdDto(1L), null, null);

        final TenantUser user = TenantDirectoryServiceMapper.toTenantUser(userDto);

        assertThat(user.userId()).isEqualTo(new UserId(5L));
        assertThat(user.role()).isEqualTo("SUPERADMIN");
        assertThat(user.departmentCode()).isEqualTo(new DepartmentCode("KT1"));
        assertThat(user.deleted()).isFalse();
    }

    @Test
    void shouldMapCreateUserCommandToAuthorizationRequest() {
        final CreateTenantUserCommand command = new CreateTenantUserCommand("Jan", "Kowalski", "jkowalski",
                "jan@test.pl", "ADMIN", new DepartmentCode("KT1"), "pl");

        final CreateTenantUserApiRequest request = TenantDirectoryServiceMapper.toCreateTenantUserApiRequest(command);

        assertThat(request.departmentCode()).isEqualTo("KT1");
        assertThat(request.role()).isEqualTo("ADMIN");
    }

    @Test
    void shouldMapDepartmentDetails() {
        final DepartmentDetailsDto departmentDto = new DepartmentDetailsDto(new DepartmentIdDto(3L),
                new DepartmentCodeDto("KT2"), "Katowice", "Testowa 1", "40-001", "PL", "1234567890", "+48123456789",
                "08:00-16:00", "kt2@test.pl", DepartmentTypeDto.BRANCH, DepartmentStatusDto.ACTIVE);

        final TenantDepartment department = TenantDirectoryServiceMapper.toTenantDepartment(departmentDto);

        assertThat(department.departmentCode()).isEqualTo(new DepartmentCode("KT2"));
        assertThat(department.departmentType()).isEqualTo("BRANCH");
        assertThat(department.status()).isEqualTo("ACTIVE");
    }

    @Test
    void shouldMapCreateDepartmentCommand() {
        final CreateTenantDepartmentCommand command = departmentCommand("WAREHOUSE");

        final CreateDepartmentApiRequest request = TenantDirectoryServiceMapper.toCreateDepartmentApiRequest(command);

        assertThat(request.departmentCode()).isEqualTo(new DepartmentCodeDto("KT2"));
        assertThat(request.departmentType()).isEqualTo(DepartmentTypeDto.WAREHOUSE);
    }

    @Test
    void shouldRejectUnknownDepartmentType() {
        final CreateTenantDepartmentCommand command = departmentCommand("CASTLE");

        assertThrows(IllegalArgumentException.class,
                () -> TenantDirectoryServiceMapper.toCreateDepartmentApiRequest(command));
    }

    @Test
    void shouldMapCourierAndKeepMissingSupplierCodeEmpty() {
        final SupplierDetailsDto supplierDto = new SupplierDetailsDto(9L, new SupplierCodeDto("abcdef"), "Adam", "Nowak",
                "+48111222333", "KT1", "ACTIVE");
        final CreateTenantCourierCommand command = new CreateTenantCourierCommand(null, "Adam", "Nowak",
                "+48111222333", new DepartmentCode("KT1"));

        final TenantCourier courier = TenantDirectoryServiceMapper.toTenantCourier(supplierDto);
        final CreateSupplierApiRequest request = TenantDirectoryServiceMapper.toCreateSupplierApiRequest(command);

        assertThat(courier.supplierCode()).isEqualTo(new SupplierCode("abcdef"));
        assertThat(courier.departmentCode()).isEqualTo(new DepartmentCode("KT1"));
        assertThat(request.supplierCode()).isNull();
        assertThat(request.departmentCode()).isEqualTo("KT1");
    }

    private CreateTenantDepartmentCommand departmentCommand(final String departmentType) {
        return new CreateTenantDepartmentCommand(new DepartmentCode("KT2"), "Katowice", "Testowa 1", "40-001", "PL",
                "1234567890", "+48123456789", "08:00-16:00", "kt2@test.pl", departmentType);
    }
}
