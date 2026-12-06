package com.warehouse.returntoken.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenState;
import com.warehouse.returntoken.infrastructure.adapter.secondary.ReturnTokenReadRepository;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;
import com.warehouse.returntoken.infrastructure.adapter.secondary.mapper.ReturnTokenPersistenceMapper;

@DataJpaTest
@ContextConfiguration(classes = ReturnTokenSchemaTest.ReturnTokenSchemaTestConfiguration.class)
@TestPropertySource(properties = {
        "spring.liquibase.enabled=true",
        "spring.liquibase.change-log=classpath:/db/changelog/db.changelog-master.xml",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class ReturnTokenSchemaTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(7L);
    private static final OperatorId OPERATOR_ID = new OperatorId(3L);
    private static final Instant NOW = Instant.parse("2026-12-05T10:00:00Z");

    @EntityScan(basePackageClasses = ReturnTokenEntity.class)
    @EnableJpaRepositories(basePackageClasses = ReturnTokenReadRepository.class)
    static class ReturnTokenSchemaTestConfiguration {
    }

    @Autowired
    private ReturnTokenReadRepository repository;

    private final ReturnTokenPersistenceMapper mapper = new ReturnTokenPersistenceMapper();

    @Test
    void shouldKeepTokenHistoryAndFindLatestTokenForShipment() {
        repository.save(mapper.toEntity(returnToken(1L, ReturnTokenStatus.REVOKED, NOW.minus(1, ChronoUnit.HOURS))));
        repository.save(mapper.toEntity(returnToken(2L, ReturnTokenStatus.ISSUED, NOW)));

        final List<ReturnTokenEntity> tokens = repository.findAll();
        final ReturnToken latest = repository
                .findFirstByShipmentIdAndOperatorIdOrderByCreatedAtDesc(SHIPMENT_ID, OPERATOR_ID)
                .map(mapper::toDomain)
                .orElseThrow();
        final ReturnToken active = repository
                .findByShipmentIdAndStatusAndOperatorId(SHIPMENT_ID, ReturnTokenStatus.ISSUED, OPERATOR_ID)
                .map(mapper::toDomain)
                .orElseThrow();

        assertThat(tokens).hasSize(2);
        assertThat(latest.getReturnTokenId()).isEqualTo(new ReturnTokenId(2L));
        assertThat(active.getReturnTokenId()).isEqualTo(new ReturnTokenId(2L));
    }

    private ReturnToken returnToken(final Long id, final ReturnTokenStatus status, final Instant createdAt) {
        final boolean revoked = ReturnTokenStatus.REVOKED.equals(status);
        return ReturnToken.rehydrate(new ReturnTokenState(new ReturnTokenId(id), "digest-" + id, SHIPMENT_ID,
                new DepartmentId(1L), OPERATOR_ID, status, 0, createdAt.plus(200, ChronoUnit.HOURS), createdAt, createdAt, null,
                revoked ? createdAt : null, null, revoked ? RevocationReason.REISSUED : null, new UserId(5L), null,
                revoked ? new UserId(5L) : null, null));
    }
}
