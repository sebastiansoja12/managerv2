package com.warehouse.returntoken.application.port.primary.result;

import java.util.List;

import com.warehouse.returntoken.domain.vo.Supplier;

public record ReturnTokenResponse(List<ReturnPackageResponse> returnPackageResponses, Supplier supplier) {
}
