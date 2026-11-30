package com.warehouse.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.e2e.client.ManagerSessionClient;

class DeviceActivationE2ETest extends AbstractE2ETest {

    private static final String DEVICE_ACTIVATIONS = "/internal/device-activations";

    private final ManagerSessionClient anonymous;

    DeviceActivationE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.anonymous = ManagerSessionClient.anonymous("http://localhost:" + serverPort + "/v1/api");
    }

    @Test
    void shouldRejectActivationWithoutCode() {
        final HttpResponse<String> response = anonymous.post(DEVICE_ACTIVATIONS, "{}");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(400);
    }

    @Test
    void shouldRejectActivationWithUnsupportedDeviceType() {
        final HttpResponse<String> response = anonymous.post(DEVICE_ACTIVATIONS,
                "{\"activationCode\":\"ABCD-EFGH\",\"installationId\":\"e2e-installation\",\"deviceType\":\"TOASTER\"}");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(400);
    }

    @Test
    void shouldRejectUnknownActivationCode() {
        final HttpResponse<String> response = anonymous.post(DEVICE_ACTIVATIONS,
                "{\"activationCode\":\"ABCD-EFGH\",\"installationId\":\"e2e-installation\",\"deviceType\":\"SCANNER\"}");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(401);
    }
}
