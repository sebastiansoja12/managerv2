package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

import java.util.List;

public record ReturnTokenIssuanceRequestDto(List<ReturnTokenIssueDto> returns) {
}
