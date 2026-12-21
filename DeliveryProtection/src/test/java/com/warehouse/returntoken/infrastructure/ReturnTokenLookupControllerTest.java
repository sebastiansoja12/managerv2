package com.warehouse.returntoken.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.application.port.primary.ReturnTokenPort;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenLookupCommand;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenLookupOutcome;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookup;
import com.warehouse.returntoken.infrastructure.adapter.primary.ReturnTokenController;
import com.warehouse.security.domain.vo.UserContext;

class ReturnTokenLookupControllerTest {

    private static final UserContext USER_CONTEXT = new UserContext(new UserId(11L), new OperatorId(7L),
            new DepartmentId(5L));
    private static final String REQUEST_BODY = "{\"token\":\"123456\",\"deviceId\":\"TL:1\"}";

    private final ReturnTokenPort returnTokenPort = mock(ReturnTokenPort.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ReturnTokenController(returnTokenPort))
            .setCustomArgumentResolvers(new HandlerMethodArgumentResolver() {
                @Override
                public boolean supportsParameter(final MethodParameter parameter) {
                    return UserContext.class.equals(parameter.getParameterType());
                }

                @Override
                public Object resolveArgument(final MethodParameter parameter,
                                              final ModelAndViewContainer mavContainer,
                                              final NativeWebRequest webRequest,
                                              final WebDataBinderFactory binderFactory) {
                    return USER_CONTEXT;
                }
            })
            .build();

    @Test
    void shouldReturnShipmentWhenFound() throws Exception {
        when(returnTokenPort.lookup(any(ReturnTokenLookupCommand.class)))
                .thenReturn(new ReturnTokenLookup(ReturnTokenLookupOutcome.FOUND, new ShipmentId(42L)));

        mockMvc.perform(post("/return-tokens/lookup").contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"shipmentId\":{\"value\":42}}"));
    }

    @Test
    void shouldReturnNotFoundWithEmptyBody() throws Exception {
        assertEmptyBodyStatus(ReturnTokenLookupOutcome.NOT_FOUND, 404);
    }

    @Test
    void shouldReturnConflictWithEmptyBodyWhenAlreadyRedeemed() throws Exception {
        assertEmptyBodyStatus(ReturnTokenLookupOutcome.ALREADY_REDEEMED, 409);
    }

    @Test
    void shouldReturnTooManyRequestsWithEmptyBody() throws Exception {
        assertEmptyBodyStatus(ReturnTokenLookupOutcome.TOO_MANY_ATTEMPTS, 429);
    }

    @Test
    void shouldBuildCommandFromCallerContext() throws Exception {
        when(returnTokenPort.lookup(any(ReturnTokenLookupCommand.class)))
                .thenReturn(new ReturnTokenLookup(ReturnTokenLookupOutcome.NOT_FOUND, null));

        mockMvc.perform(post("/return-tokens/lookup").contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY));

        final ArgumentCaptor<ReturnTokenLookupCommand> captor = ArgumentCaptor.forClass(ReturnTokenLookupCommand.class);
        verify(returnTokenPort).lookup(captor.capture());
        final ReturnTokenLookupCommand command = captor.getValue();
        assertThat(command.code().value()).isEqualTo("123456");
        assertThat(command.departmentId()).isEqualTo(USER_CONTEXT.departmentId());
        assertThat(command.operatorId()).isEqualTo(USER_CONTEXT.operatorId());
        assertThat(command.userId()).isEqualTo(USER_CONTEXT.userId());
        assertThat(command.deviceId()).isEqualTo(new DeviceId("TL:1"));
    }

    @Test
    void shouldKeepMissingDeviceIdNull() throws Exception {
        when(returnTokenPort.lookup(any(ReturnTokenLookupCommand.class)))
                .thenReturn(new ReturnTokenLookup(ReturnTokenLookupOutcome.NOT_FOUND, null));

        mockMvc.perform(post("/return-tokens/lookup").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"123456\"}"));

        final ArgumentCaptor<ReturnTokenLookupCommand> captor = ArgumentCaptor.forClass(ReturnTokenLookupCommand.class);
        verify(returnTokenPort).lookup(captor.capture());
        assertThat(captor.getValue().deviceId()).isNull();
    }

    private void assertEmptyBodyStatus(final ReturnTokenLookupOutcome outcome, final int expectedStatus)
            throws Exception {
        when(returnTokenPort.lookup(any(ReturnTokenLookupCommand.class)))
                .thenReturn(new ReturnTokenLookup(outcome, null));

        mockMvc.perform(post("/return-tokens/lookup").contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().string(""));
    }
}
