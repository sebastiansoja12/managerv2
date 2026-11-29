package com.warehouse.eventoutbox.system;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


public class SystemVariables {

    private static final Logger log = LoggerFactory.getLogger(SystemVariables.class);

    private final Map<SystemVariableKey, String> values = new ConcurrentHashMap<>();
    private final ApplicationEventPublisher eventPublisher;

    public SystemVariables(final ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /** The current value, or the definition's default when the variable is unset or holds an invalid value. */
    public <T> T get(final SystemVariableDefinition<T> definition) {
        final String value = this.values.get(definition.key());
        if (value == null) {
            return definition.defaultValue();
        }
        try {
            return definition.parse(value);
        } catch (final IllegalArgumentException exception) {
            log.warn("[system-variables] ignoring invalid value '{}' of {}: {}; using default {}", value,
                    definition.key().value(), exception.getMessage(), definition.defaultText());
            return definition.defaultValue();
        }
    }

    /** The raw text value, empty when the variable is unset. */
    public Optional<String> value(final SystemVariableKey key) {
        return Optional.ofNullable(this.values.get(key));
    }

    public void apply(final SystemVariableKey key, final String value) {
        final String previous = value == null ? this.values.remove(key) : this.values.put(key, value);
        if (Objects.equals(previous, value)) {
            return;
        }
        log.info("[system-variables] {} changed from {} to {}", key.value(), previous, value);
        if (this.eventPublisher != null) {
            this.eventPublisher.publishEvent(new SystemVariableChangedEvent(key, previous, value));
        }
    }
}
