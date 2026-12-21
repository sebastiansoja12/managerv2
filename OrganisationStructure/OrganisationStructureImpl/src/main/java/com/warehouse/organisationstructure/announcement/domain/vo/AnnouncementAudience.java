package com.warehouse.organisationstructure.announcement.domain.vo;

import com.warehouse.commonassets.identificator.OperatorId;

public record AnnouncementAudience(OperatorId operatorId, String role) {
}
