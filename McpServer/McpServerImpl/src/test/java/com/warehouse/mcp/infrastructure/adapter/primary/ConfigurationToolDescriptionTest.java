package com.warehouse.mcp.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.ai.tool.annotation.Tool;

class ConfigurationToolDescriptionTest {

    @ParameterizedTest
    @MethodSource("configurationTools")
    void shouldNameSettingsThatHaveNoEffectYet(final Class<?> tools, final String toolName) {
        final String description = Arrays.stream(tools.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Tool.class))
                .map(method -> method.getAnnotation(Tool.class))
                .filter(tool -> tool.name().equals(toolName))
                .map(Tool::description)
                .findFirst()
                .orElseThrow();

        assertThat(description)
                .contains("stored but have no effect yet")
                .contains("all of FLEET, SORTING and PICKUP_POINTS")
                .contains("COMMUNICATION except defaultCustomerLanguage")
                .contains("REGIONAL except timeZone")
                .contains("returnConfiguration, slaConfiguration, dataRetentionConfiguration")
                .doesNotContain("notifySenderOnException");
    }

    private static Stream<Arguments> configurationTools() {
        return Stream.of(
                Arguments.of(ManagerMcpTools.class, "get_configuration"),
                Arguments.of(ManagerMcpCommandTools.class, "update_configuration"));
    }
}
