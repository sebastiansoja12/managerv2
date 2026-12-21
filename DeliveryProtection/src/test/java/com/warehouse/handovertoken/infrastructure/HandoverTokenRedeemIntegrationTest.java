package com.warehouse.handovertoken.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.MethodParameter;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.application.port.secondary.HandoverTokenRepository;
import com.warehouse.handovertoken.configuration.HandoverTokenConfiguration;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;
import com.warehouse.handovertoken.domain.vo.HandoverTokenState;
import com.warehouse.handovertoken.infrastructure.adapter.primary.HandoverTokenController;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.HandoverTokenReadRepository;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.entity.HandoverTokenEntity;
import com.warehouse.security.domain.vo.UserContext;

@SpringBootTest(classes = HandoverTokenRedeemIntegrationTest.HandoverTokenRedeemTestConfiguration.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class HandoverTokenRedeemIntegrationTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(7L);
    private static final OperatorId OPERATOR_ID = new OperatorId(3L);
    private static final UserContext USER_CONTEXT = new UserContext(new UserId(11L), OPERATOR_ID,
            new DepartmentId(5L));
    private static final HandoverTokenCode CODE = new HandoverTokenCode("482913");
    private static final String REDEEM_URL = "/handover-tokens/redeem";
    private static final long WINNER_USER_ID = 99L;

    static class ConcurrentUpdateHandoverTokenRepository implements HandoverTokenRepository {

        private final HandoverTokenRepository delegate;
        private Runnable afterFind = () -> {
        };

        ConcurrentUpdateHandoverTokenRepository(final HandoverTokenRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean existsByRequestId(final HandoverTokenRequestId requestId) {
            return delegate.existsByRequestId(requestId);
        }

        @Override
        public boolean existsRequestedAfter(final ShipmentId shipmentId, final OperatorId operatorId,
                                            final Instant requestedAt) {
            return false;
        }

        @Override
        public Optional<HandoverToken> findLatestByShipmentId(final ShipmentId shipmentId,
                                                                        final OperatorId operatorId) {
            final Optional<HandoverToken> found = delegate.findLatestByShipmentId(shipmentId, operatorId);
            afterFind.run();
            return found;
        }

        @Override
        public void createOrUpdate(final HandoverToken handoverToken) {
            delegate.createOrUpdate(handoverToken);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
    @EntityScan(basePackageClasses = HandoverTokenEntity.class)
    @EnableJpaRepositories(basePackageClasses = HandoverTokenReadRepository.class)
    @Import(HandoverTokenConfiguration.class)
    static class HandoverTokenRedeemTestConfiguration {

        @Bean
        static BeanPostProcessor concurrentUpdateRepositoryPostProcessor() {
            return new BeanPostProcessor() {
                @Override
                public Object postProcessAfterInitialization(final Object bean, final String beanName)
                        throws BeansException {
                    return bean instanceof HandoverTokenRepository handoverTokenRepository
                            ? new ConcurrentUpdateHandoverTokenRepository(handoverTokenRepository)
                            : bean;
                }
            };
        }
    }

    private final HandoverTokenReadRepository handoverTokens;
    private final HandoverTokenRepository handoverTokenRepository;
    private final HandoverTokenCodeHasher codeHasher;
    private final PlatformTransactionManager transactionManager;
    private final JdbcTemplate jdbc;
    private final MockMvc mockMvc;

    HandoverTokenRedeemIntegrationTest(final HandoverTokenReadRepository handoverTokens,
                                       final HandoverTokenRepository handoverTokenRepository,
                                       final HandoverTokenCodeHasher codeHasher,
                                       final PlatformTransactionManager transactionManager,
                                       final JdbcTemplate jdbc,
                                       final HandoverTokenPort handoverTokenPort) {
        this.handoverTokens = handoverTokens;
        this.handoverTokenRepository = handoverTokenRepository;
        this.codeHasher = codeHasher;
        this.transactionManager = transactionManager;
        this.jdbc = jdbc;
        this.mockMvc = MockMvcBuilders.standaloneSetup(new HandoverTokenController(handoverTokenPort))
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
    }

    @BeforeEach
    void setUp() {
        handoverTokens.deleteAll();
        ((ConcurrentUpdateHandoverTokenRepository) handoverTokenRepository).afterFind = () -> {
        };
        final Instant now = Instant.now();
        handoverTokens.saveAndFlush(new HandoverTokenEntity(new HandoverTokenState(new HandoverTokenId(1L),
                new HandoverTokenRequestId(UUID.randomUUID()), SHIPMENT_ID, OPERATOR_ID,
                codeHasher.hash(SHIPMENT_ID, CODE), HandoverTokenStatus.ISSUED, 0, now, now.plus(Duration.ofHours(1)),
                now, now, null, null, null, null, null, null)));
    }

    @Test
    void shouldAnswerConflictAndKeepWinnerStateWhenTokenChangedConcurrently() throws Exception {
        ((ConcurrentUpdateHandoverTokenRepository) handoverTokenRepository).afterFind = this::commitConcurrentRedemption;

        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"shipmentId\":{\"value\":7},\"code\":\"482913\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().string(""));

        final Map<String, Object> stored = jdbc.queryForMap(
                "SELECT status, redeemed_by, failed_attempts, version FROM handover_tokens WHERE shipment_id = 7");
        assertThat(stored.get("status")).isEqualTo("CONSUMED");
        assertThat(((Number) stored.get("redeemed_by")).longValue()).isEqualTo(WINNER_USER_ID);
        assertThat(((Number) stored.get("failed_attempts")).intValue()).isZero();
        assertThat(((Number) stored.get("version")).longValue()).isEqualTo(1L);
    }

    @Test
    void shouldRedeemAndPersistConsumedTokenWithoutConcurrentChange() throws Exception {
        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"shipmentId\":{\"value\":7},\"code\":\"482913\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"result\":\"CONFIRMED\"}"));

        final Map<String, Object> stored = jdbc.queryForMap(
                "SELECT status, redeemed_by FROM handover_tokens WHERE shipment_id = 7");
        assertThat(stored.get("status")).isEqualTo("CONSUMED");
        assertThat(((Number) stored.get("redeemed_by")).longValue()).isEqualTo(USER_CONTEXT.userId().value());
    }

    @Test
    void shouldAnswerInvalidAndCountAttemptForNonNumericCode() throws Exception {
        assertInvalidAndCounted("abcdef");
    }

    @Test
    void shouldAnswerInvalidAndCountAttemptForVeryLongCode() throws Exception {
        assertInvalidAndCounted("9".repeat(100_000));
    }

    private void assertInvalidAndCounted(final String code) throws Exception {
        mockMvc.perform(post(REDEEM_URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"shipmentId\":{\"value\":7},\"code\":\"" + code + "\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"result\":\"INVALID\"}"));

        final Map<String, Object> stored = jdbc.queryForMap(
                "SELECT status, failed_attempts FROM handover_tokens WHERE shipment_id = 7");
        assertThat(stored.get("status")).isEqualTo("ISSUED");
        assertThat(((Number) stored.get("failed_attempts")).intValue()).isEqualTo(1);
    }

    private void commitConcurrentRedemption() {
        final TransactionTemplate separateTransaction = new TransactionTemplate(transactionManager);
        separateTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        separateTransaction.executeWithoutResult(transactionStatus -> jdbc.update(
                "UPDATE handover_tokens SET status = 'CONSUMED', redeemed_by = ?, version = version + 1 "
                        + "WHERE shipment_id = 7", WINNER_USER_ID));
    }
}
