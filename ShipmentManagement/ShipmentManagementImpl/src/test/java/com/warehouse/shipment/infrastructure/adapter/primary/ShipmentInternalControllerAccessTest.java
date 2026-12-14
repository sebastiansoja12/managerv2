package com.warehouse.shipment.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.bind.annotation.PutMapping;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.UserPermission;

class ShipmentInternalControllerAccessTest {

    @ParameterizedTest
    @ValueSource(strings = {"/status", "/tracking-numbers/{trackingNumber}/status", "/deliveries"})
    void shouldAllowManualStatusChangeOnlyForAdminAndManager(final String path) {
        final List<Method> endpoints = Arrays.stream(ShipmentInternalController.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(PutMapping.class))
                .filter(method -> Arrays.asList(method.getAnnotation(PutMapping.class).value()).contains(path))
                .toList();

        assertThat(endpoints).hasSize(1);
        final AccessUserControl access = endpoints.getFirst().getAnnotation(AccessUserControl.class);
        assertThat(access).isNotNull();
        assertThat(access.permissions())
                .containsExactlyInAnyOrder(UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE);
    }
}
