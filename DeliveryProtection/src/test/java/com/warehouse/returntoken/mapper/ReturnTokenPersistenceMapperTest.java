package com.warehouse.returntoken.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenState;
import com.warehouse.returntoken.infrastructure.adapter.secondary.mapper.ReturnTokenPersistenceMapper;

class ReturnTokenPersistenceMapperTest {

    private final ReturnTokenPersistenceMapper mapper = new ReturnTokenPersistenceMapper();

    @Test
    void shouldKeepEveryFieldInDomainToEntityToDomainRoundTrip() {
        final ReturnToken returnToken = ReturnToken.rehydrate(new ReturnTokenState(new ReturnTokenId(1L), "digest",
                new ShipmentId(2L), new DepartmentId(3L), new OperatorId(4L), ReturnTokenStatus.REVOKED, 2,
                Instant.parse("2026-12-10T00:00:00Z"), Instant.parse("2026-12-01T00:00:00Z"),
                Instant.parse("2026-12-02T00:00:00Z"), Instant.parse("2026-12-03T00:00:00Z"),
                Instant.parse("2026-12-04T00:00:00Z"), Instant.parse("2026-12-05T00:00:00Z"),
                RevocationReason.REISSUED, new UserId(5L), new UserId(6L), new UserId(7L), 8L));

        final ReturnToken mapped = mapper.toDomain(mapper.toEntity(returnToken));

        assertThat(mapped).isEqualToComparingFieldByField(returnToken);
    }
}
