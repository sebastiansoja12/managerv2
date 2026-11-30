package com.warehouse.eventoutbox.system;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class SystemVariableDefinitionTest {

    enum Mode { FAST, SAFE }

    @Test
    void shouldParseEnumCaseInsensitivelyAndListAllowedValues() {
        final SystemVariableDefinition<Mode> mode = SystemVariableDefinition.ofEnum("test.mode", Mode.class, Mode.SAFE, "mode");

        assertThat(mode.parse(" fast ")).isEqualTo(Mode.FAST);
        assertThat(mode.normalize("fast")).isEqualTo("FAST");
        assertThat(mode.allowedValues()).containsExactly("FAST", "SAFE");
        assertThat(mode.type()).isEqualTo(SystemVariableType.ENUM);
        assertThatThrownBy(() -> mode.parse("slow")).hasMessageContaining("test.mode").hasMessageContaining("FAST");
    }

    @Test
    void shouldValidateIntegerRange() {
        final SystemVariableDefinition<Integer> limit = SystemVariableDefinition.ofInteger("test.limit", 10, 1, 100, "limit");

        assertThat(limit.parse("42")).isEqualTo(42);
        assertThatThrownBy(() -> limit.parse("0")).hasMessageContaining("between 1 and 100");
        assertThatThrownBy(() -> limit.parse("ten")).hasMessageContaining("whole number");
    }

    @Test
    void shouldParseBooleanDurationAndString() {
        assertThat(SystemVariableDefinition.ofBoolean("test.flag", false, "flag").parse("TRUE")).isTrue();
        assertThat(SystemVariableDefinition.ofDuration("test.timeout", Duration.ofSeconds(30), "timeout").normalize("5m"))
                .isEqualTo("PT5M");
        assertThatThrownBy(() -> SystemVariableDefinition.ofDuration("test.timeout", Duration.ZERO, "t").parse("-5s"))
                .hasMessageContaining("negative");
        assertThatThrownBy(() -> SystemVariableDefinition.ofString("test.banner", "", 3, "banner").parse("long"))
                .hasMessageContaining("3 characters");
    }
}
