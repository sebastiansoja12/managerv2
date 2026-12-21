package com.warehouse.handovertoken.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.vo.HandoverTokenState;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.HandoverTokenReadRepository;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.entity.HandoverTokenEntity;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.mapper.HandoverTokenPersistenceMapper;

@DataJpaTest
@ContextConfiguration(classes = HandoverTokenSchemaTest.HandoverTokenSchemaTestConfiguration.class)
@TestPropertySource(properties = {
        "spring.liquibase.enabled=true",
        "spring.liquibase.change-log=classpath:/db/changelog/db.changelog-master.xml",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class HandoverTokenSchemaTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(7L);
    private static final OperatorId OPERATOR_ID = new OperatorId(3L);
    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");

    @EntityScan(basePackageClasses = HandoverTokenEntity.class)
    @EnableJpaRepositories(basePackageClasses = HandoverTokenReadRepository.class)
    static class HandoverTokenSchemaTestConfiguration {
    }

    @Autowired
    private HandoverTokenReadRepository repository;

    private final HandoverTokenPersistenceMapper mapper = new HandoverTokenPersistenceMapper();

    @Test
    void shouldFindLatestTokenByRequestTime() {
        repository.saveAndFlush(mapper.toEntity(handoverToken(1L, UUID.randomUUID(), HandoverTokenStatus.REVOKED,
                NOW.minus(Duration.ofHours(1)))));
        repository.saveAndFlush(mapper.toEntity(handoverToken(2L, UUID.randomUUID(), HandoverTokenStatus.ISSUED,
                NOW)));

        final HandoverToken latest = repository
                .findFirstByShipmentIdAndOperatorIdOrderByRequestedAtDesc(SHIPMENT_ID, OPERATOR_ID)
                .map(mapper::toDomain)
                .orElseThrow();

        assertThat(repository.findAll()).hasSize(2);
        assertThat(latest.getHandoverTokenId()).isEqualTo(new HandoverTokenId(2L));
        assertThat(latest.getRequestedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldRejectSecondTokenForSameRequest() {
        final UUID requestId = UUID.randomUUID();
        repository.saveAndFlush(mapper.toEntity(handoverToken(1L, requestId, HandoverTokenStatus.ISSUED, NOW)));
        assertThat(repository.existsByRequestId(new HandoverTokenRequestId(requestId))).isTrue();

        assertThatThrownBy(() -> repository.saveAndFlush(mapper.toEntity(handoverToken(2L, requestId,
                HandoverTokenStatus.ISSUED, NOW.plusSeconds(1)))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private HandoverToken handoverToken(final Long id, final UUID requestId, final HandoverTokenStatus status,
                                        final Instant requestedAt) {
        final boolean revoked = HandoverTokenStatus.REVOKED.equals(status);
        return HandoverToken.rehydrate(new HandoverTokenState(new HandoverTokenId(id),
                new HandoverTokenRequestId(requestId), SHIPMENT_ID, OPERATOR_ID, "digest-" + id, status, 0,
                requestedAt, requestedAt.plus(Duration.ofHours(24)), requestedAt, requestedAt, null,
                revoked ? requestedAt : null, null, revoked ? RevocationReason.REISSUED : null, null, null));
    }
}
