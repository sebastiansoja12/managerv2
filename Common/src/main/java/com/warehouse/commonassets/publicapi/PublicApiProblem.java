package com.warehouse.commonassets.publicapi;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemDetailsException;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PublicApiProblem(String type, String title, int status, String detail, String instance, String code,
                               List<String> errors) {

    public static final String ERRORS_PROPERTY = "errors";

    public static PublicApiProblem from(final ProblemDetailsException exception, final ProblemDetails details) {
        return new PublicApiProblem(details.getType(), details.getTitle(), details.getStatus(), details.getDetail(),
                details.getInstance(), exception.getCode().name(),
                exception.getProperties().get(ERRORS_PROPERTY) instanceof List<?> errors
                        ? errors.stream().map(String::valueOf).toList()
                        : null);
    }
}
