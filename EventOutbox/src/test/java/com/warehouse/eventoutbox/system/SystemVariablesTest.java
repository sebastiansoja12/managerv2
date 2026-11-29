package com.warehouse.eventoutbox.system;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class SystemVariablesTest {

    private static final SystemVariableDefinition<Integer> LIMIT =
            SystemVariableDefinition.ofInteger("test.limit", 10, 1, 100, "limit");

    private final List<Object> events = new ArrayList<>();
    private final SystemVariables systemVariables = new SystemVariables(this.events::add);

    @Test
    void shouldReturnDefaultUntilSetAndTypedValueAfterwards() {
        assertThat(this.systemVariables.get(LIMIT)).isEqualTo(10);

        this.systemVariables.apply(LIMIT.key(), "25");

        assertThat(this.systemVariables.get(LIMIT)).isEqualTo(25);
    }

    @Test
    void shouldFallBackToDefaultForInvalidStoredValue() {
        this.systemVariables.apply(LIMIT.key(), "1000");

        assertThat(this.systemVariables.get(LIMIT)).isEqualTo(10);
    }

    @Test
    void shouldPublishChangeEventOnlyWhenValueChanges() {
        this.systemVariables.apply(LIMIT.key(), "25");
        this.systemVariables.apply(LIMIT.key(), "25");
        this.systemVariables.apply(LIMIT.key(), "30");

        assertThat(this.events).containsExactly(
                new SystemVariableChangedEvent(LIMIT.key(), null, "25"),
                new SystemVariableChangedEvent(LIMIT.key(), "25", "30"));
        assertThat(((SystemVariableChangedEvent) this.events.getFirst()).concerns(LIMIT)).isTrue();
    }
}
