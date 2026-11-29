package com.warehouse.eventoutbox.system;


public record SystemVariableChangedEvent(SystemVariableKey key, String previousValue, String value) {

    public boolean concerns(final SystemVariableDefinition<?> definition) {
        return definition.key().equals(this.key);
    }
}
