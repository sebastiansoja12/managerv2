package com.warehouse.jwtsecurity;

public record AccessTokenClaims(Long userId, Long operatorId, Long departmentId, String subject) {
}
