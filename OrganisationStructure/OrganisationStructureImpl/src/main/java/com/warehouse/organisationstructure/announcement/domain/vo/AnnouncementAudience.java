package com.warehouse.organisationstructure.announcement.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;

public record AnnouncementAudience(TenantId operatorId, String role) {
}
