package com.warehouse.billing;

import com.warehouse.auth.configuration.ApiExposureProperties;
import com.warehouse.auth.configuration.AuthCookieService;
import com.warehouse.auth.configuration.AuthProperties;
import com.warehouse.auth.configuration.DepartmentReadSyncBasicAuthenticationFilter;
import com.warehouse.auth.configuration.SecurityConfiguration;
import com.warehouse.auth.configuration.ShipmentReadSyncBasicAuthenticationFilter;
import com.warehouse.auth.configuration.UserAuthenticationEntryPoint;
import com.warehouse.auth.configuration.access.AccessUserControlAspect;
import com.warehouse.auth.configuration.access.AccessUserControlEvaluator;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.port.primary.PlatformOwnerAuthenticationPort;
import com.warehouse.auth.domain.port.secondary.DepartmentServicePort;
import com.warehouse.auth.domain.provider.JwtProvider;
import com.warehouse.auth.domain.service.DepartmentService;
import com.warehouse.auth.domain.service.JwtService;
import com.warehouse.auth.domain.service.LoginThrottle;
import com.warehouse.auth.domain.service.OperatorAccessPolicy;
import com.warehouse.auth.domain.service.UserService;
import com.warehouse.auth.infrastructure.adapter.secondary.UserReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.filter.JwtAuthenticationFilter;
import com.warehouse.auth.infrastructure.adapter.secondary.filter.PlatformOwnerAuthenticationFilter;
import com.warehouse.billing.customer.application.port.primary.BillingCustomerPort;
import com.warehouse.billing.customer.infrastructure.adapter.primary.BillingCustomerController;
import com.warehouse.billing.customer.infrastructure.adapter.primary.mapper.BillingCustomerWebMapper;
import com.warehouse.billing.invoice.application.port.primary.InvoicePort;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.InvoiceController;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.mapper.InvoiceWebMapper;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.infrastructure.adapter.primary.PaymentController;
import com.warehouse.billing.payment.infrastructure.adapter.primary.StripeWebhookController;
import com.warehouse.billing.payment.infrastructure.adapter.primary.StripeWebhookEventVerifier;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.PaymentWebMapper;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.StripeWebhookMapper;
import com.warehouse.billing.pricing.application.port.primary.PricingPort;
import com.warehouse.billing.pricing.infrastructure.adapter.primary.PricingController;
import com.warehouse.billing.pricing.infrastructure.adapter.primary.mapper.PricingWebMapper;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;
import jakarta.servlet.Filter;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(BillingControllerSecurityTest.TestConfiguration.class)
@TestPropertySource(properties = "billing.payment-gateway=stripe")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class BillingControllerSecurityTest {

    private static final String USER_JWT = "user-jwt";

    private static final String MANAGER_JWT = "manager-jwt";

    private static final String SHOP_JWT = "shop-jwt";

    private static final String CSRF_TOKEN = "csrf-token";

    private static final Instant ISSUED_AT = Instant.parse("2026-11-24T10:00:00Z");

    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(10L);

    private static final String PRICE_LIST = """
            {"currency":"PLN",
             "sizeClasses":[{"code":"S","maxLengthCm":60,"maxWidthCm":40,"maxHeightCm":20,"netPrice":10}],
             "weightBands":[{"fromKgInclusive":0,"toKgExclusive":10,"netSurcharge":0}],
             "serviceLevelMultipliers":{"STANDARD":1},
             "deliveryOptionSurcharges":{"COURIER":0},
             "insurancePercent":1,"vatPercent":23}""";

    private static final String CUSTOMER = """
            {"companyName":"Sklep ABC","taxId":"5260250995","street":"Długa 1",
             "postalCode":"31-147","city":"Kraków","countryCode":"PL",
             "invoiceEmail":"faktury@sklep.pl"}""";

    private final WebApplicationContext webApplicationContext;

    private final Filter springSecurityFilterChain;

    private final UserService userService;

    private final JwtService jwtService;

    private final OperatorAccessPolicy operatorAccessPolicy;

    private final DepartmentApiService departmentApiService;

    private final PricingPort pricingPort;

    private final PaymentPort paymentPort;

    private final BillingCustomerPort billingCustomerPort;

    private MockMvc mockMvc;

    BillingControllerSecurityTest(final WebApplicationContext webApplicationContext,
                                  @Qualifier("springSecurityFilterChain") final Filter springSecurityFilterChain,
                                  final UserService userService,
                                  final JwtService jwtService,
                                  final OperatorAccessPolicy operatorAccessPolicy,
                                  final DepartmentApiService departmentApiService,
                                  final PricingPort pricingPort,
                                  final PaymentPort paymentPort,
                                  final BillingCustomerPort billingCustomerPort) {
        this.webApplicationContext = webApplicationContext;
        this.springSecurityFilterChain = springSecurityFilterChain;
        this.userService = userService;
        this.jwtService = jwtService;
        this.operatorAccessPolicy = operatorAccessPolicy;
        this.departmentApiService = departmentApiService;
        this.pricingPort = pricingPort;
        this.paymentPort = paymentPort;
        this.billingCustomerPort = billingCustomerPort;
    }

    @BeforeEach
    void setUp() {
        reset(this.userService, this.jwtService, this.operatorAccessPolicy, this.departmentApiService,
                this.pricingPort, this.paymentPort, this.billingCustomerPort);
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .addFilters(this.springSecurityFilterChain)
                .build();
        when(this.operatorAccessPolicy.allowsAccess(any(), any(), anyBoolean())).thenReturn(true);
        when(this.departmentApiService.getDepartmentById(DEPARTMENT_ID))
                .thenReturn(new DepartmentDto(10L, "KT1", "Katowice", "Testowa 1", "40-001", "PL", null));
        givenJwt(USER_JWT, user(new UserId(1L), "clerk", OrganizationUser.Role.USER));
        givenJwt(MANAGER_JWT, user(new UserId(2L), "manager", OrganizationUser.Role.MANAGER));
        givenJwt(SHOP_JWT, user(new UserId(3L), "shop-7-5260250995", OrganizationUser.Role.BUSINESS_CUSTOMER));
    }

    @Test
    void shouldForbidPriceListChangeForUser() throws Exception {
        this.mockMvc.perform(as(put("/billing/price-list"), USER_JWT)
                        .contentType(MediaType.APPLICATION_JSON).content(PRICE_LIST))
                .andExpect(status().isForbidden());

        verifyNoInteractions(this.pricingPort);
    }

    @Test
    void shouldAllowPriceListReadForUser() throws Exception {
        this.mockMvc.perform(as(get("/billing/price-list"), USER_JWT))
                .andExpect(status().isOk());

        verify(this.pricingPort).getPriceList();
    }

    @Test
    void shouldAllowPriceListChangeForManager() throws Exception {
        this.mockMvc.perform(as(put("/billing/price-list"), MANAGER_JWT)
                        .contentType(MediaType.APPLICATION_JSON).content(PRICE_LIST))
                .andExpect(status().isOk());

        verify(this.pricingPort).replacePriceList(any());
    }

    @Test
    void shouldAllowCounterPaymentForUser() throws Exception {
        this.mockMvc.perform(as(post("/billing/quotes/20/counter-payment"), USER_JWT)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"method\":\"CASH\"}"))
                .andExpect(status().isOk());

        verify(this.paymentPort).recordCounterPayment(any());
    }

    @Test
    void shouldAllowCounterRefundForUser() throws Exception {
        this.mockMvc.perform(as(post("/billing/payments/1/counter-refund"), USER_JWT))
                .andExpect(status().isOk());

        verify(this.paymentPort).confirmCounterRefund(new PaymentId(1L));
    }

    @Test
    void shouldForbidCustomerCreationForUser() throws Exception {
        this.mockMvc.perform(as(post("/billing/customers"), USER_JWT)
                        .contentType(MediaType.APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isForbidden());

        verifyNoInteractions(this.billingCustomerPort);
    }

    @Test
    void shouldForbidCustomerListForUser() throws Exception {
        this.mockMvc.perform(as(get("/billing/customers"), USER_JWT))
                .andExpect(status().isForbidden());

        verifyNoInteractions(this.billingCustomerPort);
    }

    @Test
    void shouldAllowCustomerCreationForManager() throws Exception {
        this.mockMvc.perform(as(post("/billing/customers"), MANAGER_JWT)
                        .contentType(MediaType.APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isOk());

        verify(this.billingCustomerPort).create(any());
    }

    @Test
    void shouldForbidManualRefundForUser() throws Exception {
        this.mockMvc.perform(as(post("/billing/payments/1/refund"), USER_JWT))
                .andExpect(status().isForbidden());

        verifyNoInteractions(this.paymentPort);
    }

    @Test
    void shouldAllowManualRefundForManager() throws Exception {
        this.mockMvc.perform(as(post("/billing/payments/1/refund"), MANAGER_JWT))
                .andExpect(status().isOk());

        verify(this.paymentPort).requestManualRefund(new PaymentId(1L));
    }

    @Test
    void shouldForbidBillingEndpointsForBusinessCustomer() throws Exception {
        this.mockMvc.perform(as(get("/billing/payments"), SHOP_JWT))
                .andExpect(status().isUnauthorized());
        this.mockMvc.perform(as(post("/billing/quotes/20/counter-payment"), SHOP_JWT)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"method\":\"CASH\"}"))
                .andExpect(status().isUnauthorized());
        this.mockMvc.perform(as(get("/billing/invoices"), SHOP_JWT))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(this.paymentPort);
    }

    @Test
    void shouldRejectAnonymousBillingRequest() throws Exception {
        this.mockMvc.perform(get("/billing/payments"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(this.paymentPort);
    }

    @Test
    void shouldKeepStripeWebhookPublic() throws Exception {
        this.mockMvc.perform(post("/billing/webhooks/stripe").contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());
    }

    private MockHttpServletRequestBuilder as(final MockHttpServletRequestBuilder request, final String jwt) {
        return request.cookie(new Cookie("AUTH-TOKEN", jwt), new Cookie("XSRF-TOKEN", CSRF_TOKEN))
                .header("X-XSRF-TOKEN", CSRF_TOKEN);
    }

    private void givenJwt(final String jwt, final OrganizationUser user) {
        when(this.jwtService.extractUsername(jwt)).thenReturn(user.getUsername());
        when(this.userService.findUser(user.getUsername())).thenReturn(user);
        when(this.userService.findUserById(user.getUserId())).thenReturn(user);
        when(this.jwtService.extractImpersonation(jwt)).thenReturn(Optional.empty());
        when(this.jwtService.isTokenValid(jwt, user)).thenReturn(true);
        when(this.jwtService.extractIssuedAt(jwt)).thenReturn(Optional.of(ISSUED_AT));
        when(this.jwtService.extractDepartmentId(jwt)).thenReturn(Optional.empty());
    }

    private OrganizationUser user(final UserId userId, final String username, final OrganizationUser.Role role) {
        final OrganizationUser user = OrganizationUser.of(userId, username, "password", "Jan", "Nowak",
                username + "@test.pl", role, DEPARTMENT_ID, null);
        user.assignOperator(OperatorId.of(20L));
        return user;
    }

    @Configuration
    @EnableWebMvc
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    @Import({SecurityConfiguration.class, AccessUserControlAspect.class, AccessUserControlEvaluator.class,
            ExceptionHandler.class, PricingController.class, PaymentController.class,
            BillingCustomerController.class, InvoiceController.class, StripeWebhookController.class})
    static class TestConfiguration implements WebMvcConfigurer {

        @Override
        public void addFormatters(final FormatterRegistry registry) {
            registry.addConverter(String.class, PaymentId.class, source -> new PaymentId(Long.valueOf(source)));
            registry.addConverter(String.class, PriceQuoteId.class,
                    source -> new PriceQuoteId(Long.valueOf(source)));
        }

        @Bean
        UserService userService() {
            return mock(UserService.class);
        }

        @Bean
        OperatorAccessPolicy operatorAccessPolicy() {
            return mock(OperatorAccessPolicy.class);
        }

        @Bean
        JwtService jwtService() {
            return mock(JwtService.class);
        }

        @Bean
        DepartmentApiService departmentApiService() {
            return mock(DepartmentApiService.class);
        }

        @Bean
        PricingPort pricingPort() {
            return mock(PricingPort.class);
        }

        @Bean
        PricingWebMapper pricingWebMapper() {
            return mock(PricingWebMapper.class);
        }

        @Bean
        PaymentPort paymentPort() {
            return mock(PaymentPort.class);
        }

        @Bean
        PaymentWebMapper paymentWebMapper() {
            return mock(PaymentWebMapper.class);
        }

        @Bean
        BillingCustomerPort billingCustomerPort() {
            return mock(BillingCustomerPort.class);
        }

        @Bean
        BillingCustomerWebMapper billingCustomerWebMapper() {
            return mock(BillingCustomerWebMapper.class);
        }

        @Bean
        InvoicePort invoicePort() {
            return mock(InvoicePort.class);
        }

        @Bean
        InvoiceWebMapper invoiceWebMapper() {
            return mock(InvoiceWebMapper.class);
        }

        @Bean
        StripeWebhookEventVerifier stripeWebhookEventVerifier() {
            return mock(StripeWebhookEventVerifier.class);
        }

        @Bean
        StripeWebhookMapper stripeWebhookMapper() {
            return mock(StripeWebhookMapper.class);
        }

        @Bean
        ApiExposureProperties apiExposureProperties() {
            return new ApiExposureProperties();
        }

        @Bean
        AuthProperties authProperties() {
            return new AuthProperties();
        }

        @Bean
        AuthCookieService authCookieService(final AuthProperties authProperties) {
            return new AuthCookieService(authProperties, new JwtProvider());
        }

        @Bean
        AuthenticationProvider authenticationProvider() {
            return mock(AuthenticationProvider.class);
        }

        @Bean
        UserAuthenticationEntryPoint userAuthenticationEntryPoint() {
            return new UserAuthenticationEntryPoint();
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter(final JwtService jwtService,
                                                        final UserService userService,
                                                        final AuthCookieService authCookieService,
                                                        final OperatorAccessPolicy operatorAccessPolicy,
                                                        final ApiExposureProperties apiExposureProperties) {
            return new JwtAuthenticationFilter(jwtService, userService, authCookieService,
                    mock(PlatformOwnerAuthenticationPort.class), operatorAccessPolicy, apiExposureProperties,
                    new DepartmentService(mock(DepartmentServicePort.class)));
        }

        @Bean
        PlatformOwnerAuthenticationFilter platformOwnerAuthenticationFilter(
                final AuthCookieService authCookieService,
                final ApiExposureProperties apiExposureProperties) {
            return new PlatformOwnerAuthenticationFilter(mock(PlatformOwnerAuthenticationPort.class),
                    authCookieService, apiExposureProperties);
        }

        @Bean
        DepartmentReadSyncBasicAuthenticationFilter departmentReadSyncBasicAuthenticationFilter() {
            return new DepartmentReadSyncBasicAuthenticationFilter(mock(UserReadRepository.class),
                    mock(PasswordEncoder.class), mock(LoginThrottle.class));
        }

        @Bean
        ShipmentReadSyncBasicAuthenticationFilter shipmentReadSyncBasicAuthenticationFilter() {
            return new ShipmentReadSyncBasicAuthenticationFilter(mock(UserReadRepository.class),
                    mock(PasswordEncoder.class), mock(LoginThrottle.class));
        }
    }
}
