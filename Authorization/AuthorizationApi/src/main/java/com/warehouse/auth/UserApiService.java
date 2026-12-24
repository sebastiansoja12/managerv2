package com.warehouse.auth;

import com.warehouse.auth.infrastructure.dto.UserApiKeyDto;
import com.warehouse.auth.infrastructure.dto.CreateBusinessCustomerUserApiRequest;
import com.warehouse.auth.infrastructure.dto.CreateTenantUserApiRequest;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.auth.infrastructure.dto.UserIdDto;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

import java.util.List;

public interface UserApiService {
    UserDto findById(final UserId userId);
    UserDto findByUsername(final String username);
    UserIdDto findInitialUserForTenant();
    List<UserDto> findAll();
    UserIdDto createTenantUser(final TenantId tenantId, final CreateTenantUserApiRequest request);
    UserDto createBusinessCustomerUser(final CreateBusinessCustomerUserApiRequest request);
    String regenerateBusinessCustomerApiKey(final UserId userId);

    List<UserApiKeyDto> findApiKeys();

    void revokeApiKey(final UserId userId);

    int anonymizeTenantUsers();
}
