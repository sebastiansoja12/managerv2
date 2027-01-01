package com.warehouse.auth.configuration;

import java.io.IOException;

import org.springframework.http.MediaType;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.publicapi.ProblemResponses;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

public class ExternalApiProblemWriter {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    public void write(final HttpServletRequest request, final HttpServletResponse response, final ProblemCode code,
                      final int status, final String detail) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        JSON_MAPPER.writeValue(response.getOutputStream(),
                ProblemResponses.body(new ProblemDetailsException(code, status, detail), request));
    }
}
