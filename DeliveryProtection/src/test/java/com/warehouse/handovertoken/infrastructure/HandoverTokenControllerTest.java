package com.warehouse.handovertoken.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.MethodParameter;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.infrastructure.adapter.primary.HandoverTokenController;
import com.warehouse.security.domain.vo.UserContext;

class HandoverTokenControllerTest {

    private static final UserContext USER_CONTEXT = new UserContext(new UserId(11L), new OperatorId(7L),
            new DepartmentId(5L));
    private static final String REDEEM_URL = "/handover-tokens/redeem";
    private static final String REQUEST_BODY = "{\"shipmentId\":{\"value\":7},\"code\":\"123456\"}";

    private final HandoverTokenPort handoverTokenPort = mock(HandoverTokenPort.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new HandoverTokenController(handoverTokenPort))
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
    void shouldAnswerEveryVerificationWithOkAndItsName() throws Exception {
        for (final HandoverTokenVerification verification : HandoverTokenVerification.values()) {
            when(handoverTokenPort.redeem(any(RedeemHandoverTokenCommand.class))).thenReturn(verification);

            mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY))
                    .andExpect(status().isOk())
                    .andExpect(content().string("{\"result\":\"" + verification.name() + "\"}"));
        }
    }

    @Test
    void shouldBuildCommandFromCallerContext() throws Exception {
        when(handoverTokenPort.redeem(any(RedeemHandoverTokenCommand.class)))
                .thenReturn(HandoverTokenVerification.CONFIRMED);

        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY));

        final ArgumentCaptor<RedeemHandoverTokenCommand> captor = ArgumentCaptor
                .forClass(RedeemHandoverTokenCommand.class);
        verify(handoverTokenPort).redeem(captor.capture());
        final RedeemHandoverTokenCommand command = captor.getValue();
        assertThat(command.shipmentId()).isEqualTo(new ShipmentId(7L));
        assertThat(command.code().value()).isEqualTo("123456");
        assertThat(command.operatorId()).isEqualTo(USER_CONTEXT.operatorId());
        assertThat(command.userId()).isEqualTo(USER_CONTEXT.userId());
    }

    @Test
    void shouldKeepMissingCodeNull() throws Exception {
        when(handoverTokenPort.redeem(any(RedeemHandoverTokenCommand.class)))
                .thenReturn(HandoverTokenVerification.CODE_REQUIRED);

        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"shipmentId\":{\"value\":7}}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"result\":\"CODE_REQUIRED\"}"));

        final ArgumentCaptor<RedeemHandoverTokenCommand> captor = ArgumentCaptor
                .forClass(RedeemHandoverTokenCommand.class);
        verify(handoverTokenPort).redeem(captor.capture());
        assertThat(captor.getValue().code()).isNull();
    }

    @Test
    void shouldAnswerConflictOnConcurrentRedemption() throws Exception {
        when(handoverTokenPort.redeem(any(RedeemHandoverTokenCommand.class)))
                .thenThrow(new ObjectOptimisticLockingFailureException("HandoverTokenEntity", 1L));

        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY))
                .andExpect(status().isConflict())
                .andExpect(content().string(""));
    }

    @Test
    void shouldAnswerConflictOnAnyOptimisticLockingFailure() throws Exception {
        when(handoverTokenPort.redeem(any(RedeemHandoverTokenCommand.class)))
                .thenThrow(new OptimisticLockingFailureException("commit failed"));

        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON).content(REQUEST_BODY))
                .andExpect(status().isConflict())
                .andExpect(content().string(""));
    }

    @Test
    void shouldAnswerBadRequestWithoutShipmentId() throws Exception {
        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"123456\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));
        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"shipmentId\":{},\"code\":\"123456\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(handoverTokenPort);
    }
}
