package com.warehouse.billing.configuration;

import com.warehouse.billing.customer.application.port.primary.BillingCustomerPort;
import com.warehouse.billing.customer.configuration.BillingCustomerWebConfiguration;
import com.warehouse.billing.customer.infrastructure.adapter.primary.BillingCustomerController;
import com.warehouse.billing.customer.infrastructure.adapter.primary.mapper.BillingCustomerWebMapper;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.configuration.PaymentConfiguration;
import com.warehouse.billing.payment.infrastructure.adapter.primary.PaymentController;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.PaymentWebMapper;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.identificator.PaymentId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BillingIdentifierBindingTest {

    private BillingCustomerPort billingCustomerPort;

    private PaymentPort paymentPort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.billingCustomerPort = mock(BillingCustomerPort.class);
        this.paymentPort = mock(PaymentPort.class);
        final DefaultFormattingConversionService conversion = new DefaultFormattingConversionService();
        new BillingCustomerWebConfiguration(this.billingCustomerPort).addFormatters(conversion);
        new PaymentConfiguration().addFormatters(conversion);
        this.mockMvc = MockMvcBuilders
                .standaloneSetup(new BillingCustomerController(this.billingCustomerPort,
                                mock(BillingCustomerWebMapper.class)),
                        new PaymentController(this.paymentPort, mock(PaymentWebMapper.class)))
                .setConversionService(conversion)
                .build();
    }

    @Test
    void shouldBindBillingCustomerIdFromPath() throws Exception {
        this.mockMvc.perform(get("/billing/customers/5"))
                .andExpect(status().isOk());

        verify(this.billingCustomerPort).get(new BillingCustomerId(5L));
    }

    @Test
    void shouldBindPaymentIdFromPath() throws Exception {
        when(this.paymentPort.findById(new PaymentId(1L))).thenReturn(Optional.empty());

        this.mockMvc.perform(get("/billing/payments/1"))
                .andExpect(status().isNotFound());

        verify(this.paymentPort).findById(new PaymentId(1L));
    }
}
