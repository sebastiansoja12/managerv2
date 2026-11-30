package com.warehouse.platformadministration.application.port.primary.command;

import com.warehouse.eventoutbox.system.SystemVariableKey;

public record ChangeSystemVariableCommand(SystemVariableKey key, String value) {
}
