package com.warehouse.auth.application.port.primary.command;

public record CreateBusinessCustomerUserCommand(
        String username,
        String name,
        String email,
        String language) {
}
