package com.warehouse.auth.application.service;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.vo.ApiKey;
import com.warehouse.commonassets.identificator.UserId;

public interface ApiKeyEncoder {
    ApiKey encode(final OrganizationUser user);
    ApiKey encode(final UserId userId, final String apiKey);
    ApiKey decode(final ApiKey apiKey);
}
