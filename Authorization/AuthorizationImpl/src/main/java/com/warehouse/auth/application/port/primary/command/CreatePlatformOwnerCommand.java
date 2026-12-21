package com.warehouse.auth.application.port.primary.command;

public record CreatePlatformOwnerCommand(String username, String password, String firstName, String lastName,
                                         String email) {
}
