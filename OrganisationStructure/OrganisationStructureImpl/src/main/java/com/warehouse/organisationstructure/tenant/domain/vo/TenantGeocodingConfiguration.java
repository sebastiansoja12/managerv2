package com.warehouse.organisationstructure.tenant.domain.vo;

import com.warehouse.commonassets.enumeration.GeocodingProvider;

public record TenantGeocodingConfiguration(String apiUserName,
                                             String apiPassword,
                                             String apiKey,
                                             String clientNumber,
                                             String accessToken,
                                             String refreshToken,
                                             boolean enabled,
                                             GeocodingProvider provider) {
}
