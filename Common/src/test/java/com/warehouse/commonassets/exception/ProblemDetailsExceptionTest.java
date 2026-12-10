package com.warehouse.commonassets.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ProblemDetailsExceptionTest {

    @Test
    void shouldExposeCodeAsFirstProperty() {
        final ProblemDetailsException ex = new ProblemDetailsException(ProblemCode.REQUEST_REJECTED, 409, "boom", Map.of("reason", "X"));
        assertThat(ex.getCode()).isEqualTo(ProblemCode.REQUEST_REJECTED);
        assertThat(ex.getProperties()).containsExactly(entry("code", "REQUEST_REJECTED"), entry("reason", "X"));
    }

    @Test
    void shouldKeepCodeAndStatusWhenAddingProperty() {
        final ProblemDetailsException ex = new ProblemDetailsException(ProblemCode.REQUEST_REJECTED, 422, "boom").withProperty("requestId", "r1");
        assertThat(ex.getCode()).isEqualTo(ProblemCode.REQUEST_REJECTED);
        assertThat(ex.getStatus()).isEqualTo(422);
        assertThat(ex.getProperties()).containsEntry("code", "REQUEST_REJECTED").containsEntry("requestId", "r1");
    }

    @Test
    void shouldBuildProblemDetailsWithGivenTitle() {
        final ProblemDetails body = ProblemDetails.fromException(new ProblemDetailsException(ProblemCode.REQUEST_REJECTED, 404, "missing"), "/x", "Not Found");
        assertThat(body.getTitle()).isEqualTo("Not Found");
        assertThat(body.getStatus()).isEqualTo(404);
        assertThat(body.getInstance()).isEqualTo("/x");
        assertThat(body.getProperties()).containsEntry("code", "REQUEST_REJECTED");
    }

    @Test
    void shouldResolveCodeByNameWithFallback() {
        assertThat(ProblemCode.fromName("ACCESS_DENIED", ProblemCode.REQUEST_REJECTED)).isEqualTo(ProblemCode.ACCESS_DENIED);
        assertThat(ProblemCode.fromName("UNKNOWN_CODE", ProblemCode.REQUEST_REJECTED)).isEqualTo(ProblemCode.REQUEST_REJECTED);
        assertThat(ProblemCode.fromName(null, ProblemCode.REQUEST_REJECTED)).isEqualTo(ProblemCode.REQUEST_REJECTED);
    }
}
