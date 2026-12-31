package com.warehouse.shipment.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.bind.annotation.PutMapping;

class ShipmentInternalControllerAccessTest {

    @ParameterizedTest
    @ValueSource(strings = {"/status", "/tracking-numbers/{trackingNumber}/status", "/deliveries"})
    void shouldNotExposeEndpointThatSetsArbitraryStatus(final String path) {
        assertThat(Arrays.stream(ShipmentInternalController.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(PutMapping.class))
                .flatMap(method -> Arrays.stream(method.getAnnotation(PutMapping.class).value())))
                .isNotEmpty()
                .doesNotContain(path);
    }
}
