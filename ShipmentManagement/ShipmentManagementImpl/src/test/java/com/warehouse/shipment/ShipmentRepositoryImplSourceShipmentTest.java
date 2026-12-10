package com.warehouse.shipment;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.infrastructure.adapter.secondary.ShipmentRepositoryImpl;
import com.warehouse.shipment.infrastructure.adapter.secondary.entity.ShipmentEntity;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentPersistenceMapper;

class ShipmentRepositoryImplSourceShipmentTest {

    private final OperatorFilteredRepository<ShipmentEntity> writeRepository = mock(OperatorFilteredRepository.class);
    private final Criteria<ShipmentEntity> criteria = mock(Criteria.class, RETURNS_SELF);
    private final ShipmentRepositoryImpl repository = new ShipmentRepositoryImpl(writeRepository,
            mock(NoOperatorContextRepository.class), mock(ShipmentPersistenceMapper.class));

    @Test
    void shouldLookForSourceAmongShipmentsCreatedBeforeDerivedShipment() {
        final Shipment returnDraft = ShipmentFixture.builder()
                .shipmentId(new ShipmentId(21L))
                .build();
        when(writeRepository.createCriteria(ShipmentEntity.class)).thenReturn(criteria);
        when(criteria.one()).thenReturn(Optional.empty());

        assertTrue(repository.findSourceShipment(returnDraft).isEmpty());

        verify(criteria).eq("shipmentRelatedId.value", 21L);
        verify(criteria).lt("createdAt", returnDraft.getCreatedAt());
    }
}
