package com.warehouse.returning.infrastructure.adapter.secondary.api;

import java.util.List;

public record ReturnTokenIssuanceRequestApi(List<ReturnTokenIssueApi> returns) {
}
