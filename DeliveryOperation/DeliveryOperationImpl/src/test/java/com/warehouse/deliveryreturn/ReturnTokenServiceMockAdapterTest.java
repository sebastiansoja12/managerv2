package com.warehouse.deliveryreturn;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.model.ReturnTokenRequest;
import com.warehouse.deliveryreturn.domain.vo.*;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.ReturnTokenServiceMockAdapter;

public class ReturnTokenServiceMockAdapterTest {

    private final ReturnTokenServiceMockAdapter adapter = new ReturnTokenServiceMockAdapter();

    @Test
    void shouldSignDeliveryReturn() {
        final List<ReturnPackageRequest> requests = List.of(new ReturnPackageRequest(null, null, null, null, null));
        final ReturnTokenRequest request = new ReturnTokenRequest(requests, new Supplier(new SupplierId(1L), new SupplierCode("abc")));
        final ReturnTokenResponse response = adapter.sign(request);
        assertThat(response.getDeliveryReturnSignatures())
                .extracting(ReturnPackageResponse::getReturnToken)
                .extracting(ReturnToken::value)
                .containsExactly("12345");
    }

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
