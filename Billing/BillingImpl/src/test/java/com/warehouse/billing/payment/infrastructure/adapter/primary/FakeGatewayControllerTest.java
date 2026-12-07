package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.PaymentWebMapper;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.format.support.FormattingConversionService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FakeGatewayControllerTest {

    private static final PaymentId OTHER_OPERATORS_PAYMENT_ID = new PaymentId(7L);

    private final PaymentPort paymentPort = mock(PaymentPort.class);

    private final MockMvc mockMvc = mockMvc();

    @Test
    void shouldRejectFakeConfirmationOfOtherOperatorsPayment() throws Exception {
        when(this.paymentPort.findById(OTHER_OPERATORS_PAYMENT_ID)).thenReturn(Optional.empty());

        this.mockMvc.perform(post("/billing/dev/fake-gateway/7/COMPLETED"))
                .andExpect(status().isNotFound());

        verify(this.paymentPort, never()).confirmOnlinePayment(any());
    }

    @Test
    void shouldRejectFakeConfirmationThroughGet() throws Exception {
        this.mockMvc.perform(get("/billing/dev/fake-gateway/7/COMPLETED"))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(this.paymentPort);
    }

    private MockMvc mockMvc() {
        final FormattingConversionService conversion = new FormattingConversionService();
        conversion.addConverter(String.class, PaymentId.class, value -> new PaymentId(Long.valueOf(value)));
        return MockMvcBuilders
                .standaloneSetup(new FakeGatewayController(this.paymentPort, new PaymentWebMapper()))
                .setControllerAdvice(new PaymentExceptionHandler(), new ExceptionHandler())
                .setConversionService(conversion)
                .build();
    }
}
