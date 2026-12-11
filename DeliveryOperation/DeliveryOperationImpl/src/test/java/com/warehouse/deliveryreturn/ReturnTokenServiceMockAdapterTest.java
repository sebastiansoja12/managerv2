package com.warehouse.deliveryreturn;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.ReturnTokenServiceMockAdapter;

public class ReturnTokenServiceMockAdapterTest {

    private final ReturnTokenServiceMockAdapter adapter = new ReturnTokenServiceMockAdapter();

    @Test
    void shouldValidateExistingReturnToken() {
        final ReturnTokenValidationResult response = adapter.validate(
                new ReturnTokenValidationRequest(null, new ShipmentId(1L), new ReturnToken("12345")));
        assertThat(response.valid()).isTrue();
    }

    @Test
    void shouldRejectWrongReturnToken() {
        final ReturnTokenValidationResult response = adapter.validate(
                new ReturnTokenValidationRequest(null, new ShipmentId(1L), new ReturnToken("wrong")));
        assertThat(response.valid()).isFalse();
        assertThat(response.message()).isEqualTo("Wrong return token");
    }
}
