package com.warehouse.auth.infrastructure.adapter.primary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.auth.infrastructure.dto.CreateTenantUserApiRequest;
import com.warehouse.commonassets.identificator.TenantId;

class TenantUserRequestMapperTest {

    @Test
    void shouldMapTenantUserRequestToCommand() {
        final CreateTenantUserApiRequest request = new CreateTenantUserApiRequest(
                "Sebastian",
                "Soja",
                "s-soja",
                "sebastian@test.pl",
                "ADMIN",
                "TST",
                "PL"
        );

        final CreateTenantUserCommand command = TenantUserRequestMapper.toCommand(TenantId.of(12L), request);

        assertThat(command.tenantId()).isEqualTo(TenantId.of(12L));
        assertThat(command.firstName()).isEqualTo("Sebastian");
        assertThat(command.lastName()).isEqualTo("Soja");
        assertThat(command.username()).isEqualTo("s-soja");
        assertThat(command.email()).isEqualTo("sebastian@test.pl");
        assertThat(command.role()).isEqualTo("ADMIN");
        assertThat(command.departmentCode().getValue()).isEqualTo("TST");
        assertThat(command.language()).isEqualTo("PL");
    }
}
