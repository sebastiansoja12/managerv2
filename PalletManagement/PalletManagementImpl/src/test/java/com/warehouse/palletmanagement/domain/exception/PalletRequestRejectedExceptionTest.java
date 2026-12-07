package com.warehouse.palletmanagement.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.exception.ProblemCode;

class PalletRequestRejectedExceptionTest {

    @Test
    void shouldKeepKnownRemoteCode() {
        final PalletRequestRejectedException exception = new PalletRequestRejectedException(404, "PALLET_NOT_FOUND", "msg");

        assertThat(exception.getCode()).isEqualTo(ProblemCode.PALLET_NOT_FOUND);
    }

    @Test
    void shouldFallBackToGenericCodeForUnknownRemoteCode() {
        final PalletRequestRejectedException exception = new PalletRequestRejectedException(409, "SOMETHING_NEW", "msg");

        assertThat(exception.getCode()).isEqualTo(ProblemCode.PALLET_REQUEST_REJECTED);
        assertThat(exception.getDetail()).isEqualTo("msg");
        assertThat(exception.getStatus()).isEqualTo(409);
    }

    @Test
    void shouldFallBackToGenericCodeForMissingRemoteCode() {
        final PalletRequestRejectedException exception = new PalletRequestRejectedException(409, null, "msg");

        assertThat(exception.getCode()).isEqualTo(ProblemCode.PALLET_REQUEST_REJECTED);
    }
}
