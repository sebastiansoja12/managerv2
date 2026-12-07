package com.warehouse.exceptionhandler;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

class ExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new ExceptionHandler())
                .build();
    }

    @Test
    void shouldMapAccessDeniedToAccessDeniedCode() throws Exception {
        mockMvc.perform(get("/access-denied"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.properties.code").value("ACCESS_DENIED"));
    }

    @Test
    void shouldMapUnreadableBodyToMalformedRequestCode() throws Exception {
        mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.properties.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void shouldMapTypeMismatchToInvalidParameterCode() throws Exception {
        mockMvc.perform(get("/number").param("value", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.properties.code").value("INVALID_PARAMETER"));
    }

    @Test
    void shouldMapIllegalArgumentToInvalidArgumentCode() throws Exception {
        mockMvc.perform(get("/illegal-argument"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("bad input"))
                .andExpect(jsonPath("$.properties.code").value("INVALID_ARGUMENT"));
    }

    @Test
    void shouldMapValidationFailureToValidationFailedCode() throws Exception {
        mockMvc.perform(get("/invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.properties.code").value("VALIDATION_FAILED"));
    }

    @Test
    void shouldMapOtherErrorResponseToRequestRejectedCode() throws Exception {
        mockMvc.perform(get("/rejected"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.properties.code").value("REQUEST_REJECTED"));
    }

    @Test
    void shouldMapUnexpectedExceptionToInternalErrorCode() throws Exception {
        mockMvc.perform(get("/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal Server Error"))
                .andExpect(jsonPath("$.properties.code").value("INTERNAL_ERROR"));
    }

    @Test
    void shouldKeepCodeAndStatusOfProblemDetailsException() throws Exception {
        mockMvc.perform(get("/problem"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("x"))
                .andExpect(jsonPath("$.properties.code").value("REQUEST_REJECTED"));
    }

    @RestController
    static class ThrowingController {

        @GetMapping("/access-denied")
        void accessDenied() {
            throw new AccessDeniedException("no");
        }

        @PostMapping("/body")
        void body(@RequestBody final Map<String, Object> body) {
            // body is never parsed
        }

        @GetMapping("/number")
        void number(@RequestParam final int value) {
            // value is never converted
        }

        @GetMapping("/illegal-argument")
        void illegalArgument() {
            throw new IllegalArgumentException("bad input");
        }

        @GetMapping("/invalid")
        void invalid() throws Exception {
            final MethodParameter parameter = new MethodParameter(
                    ThrowingController.class.getDeclaredMethod("body", Map.class), 0);
            throw new MethodArgumentNotValidException(parameter, new BeanPropertyBindingResult(new Object(), "body"));
        }

        @GetMapping("/rejected")
        void rejected() {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "already done");
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new IllegalStateException("boom");
        }

        @GetMapping("/problem")
        void problem() {
            throw new ProblemDetailsException(ProblemCode.REQUEST_REJECTED, 409, "x");
        }
    }
}
