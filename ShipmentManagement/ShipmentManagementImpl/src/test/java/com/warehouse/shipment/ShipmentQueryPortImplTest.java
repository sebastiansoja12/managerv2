package com.warehouse.shipment;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.PalletTrackingNumber;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.searchobject.SpecificationRepository;
import com.warehouse.shipment.application.port.primary.ShipmentQueryPort;
import com.warehouse.shipment.application.port.primary.ShipmentQueryPortImpl;
import com.warehouse.shipment.application.port.primary.result.ShipmentPageResult;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.ReturningServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.application.service.RouteLogService;
import com.warehouse.shipment.application.service.ShipmentResultFactory;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;
import com.warehouse.shipment.domain.vo.ShipmentListEntry;
import com.warehouse.shipment.domain.vo.ShipmentSearchCriteria;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ShipmentQueryPortImplTest {

    private final SpecificationRepository<ShipmentSearchCriteria, ShipmentListEntry> repository = mock(SpecificationRepository.class);
    private final ShipmentReadModelRepository readModelRepository = mock(ShipmentReadModelRepository.class);
    private final ShipmentResultFactory factory = new ShipmentResultFactory(mock(DepartmentServicePort.class),
            mock(RouteLogService.class), mock(ReturningServicePort.class), readModelRepository);
    private final ShipmentQueryPort queryPort = new ShipmentQueryPortImpl(repository, factory);

    @Test
    void shouldSearchShipmentsAndMapResults() {
        final ShipmentSearchCriteria criteria = criteria(0, 50);
        final Shipment shipment = DataTestCreator.shipment();
        final ShipmentDeliveryDetails deliveryDetails = new ShipmentDeliveryDetails(new DepartmentId(3L),
                new DepartmentId(5L), new DepartmentId(3L), null, null);
        final PalletTrackingNumber palletTrackingNumber = new PalletTrackingNumber("PAL000000000001");
        when(repository.list(criteria)).thenReturn(List.of(new ShipmentListEntry(shipment, deliveryDetails, false,
                palletTrackingNumber)));
        when(repository.count(criteria)).thenReturn(1L);

        final ShipmentPageResult result = queryPort.searchShipments(criteria);

        assertEquals(1, result.content().size());
        assertEquals(shipment.snapshot(), result.content().getFirst().snapshot());
        assertEquals(deliveryDetails, result.content().getFirst().deliveryDetails());
        assertEquals(palletTrackingNumber, result.content().getFirst().palletTrackingNumber());
        verify(repository).list(criteria);
    }

    @Test
    void shouldReturnPageMetadata() {
        final ShipmentSearchCriteria criteria = criteria(2, 20);
        when(repository.list(criteria)).thenReturn(List.of());
        when(repository.count(criteria)).thenReturn(41L);

        final ShipmentPageResult result = queryPort.searchShipments(criteria);

        assertEquals(2, result.page());
        assertEquals(20, result.size());
        assertEquals(41L, result.totalElements());
        assertEquals(3, result.totalPages());
    }

    @Test
    void shouldReturnNoPagesWhenNothingFound() {
        final ShipmentSearchCriteria criteria = criteria(null, null);
        when(repository.list(criteria)).thenReturn(List.of());
        when(repository.count(criteria)).thenReturn(0L);

        final ShipmentPageResult result = queryPort.searchShipments(criteria);

        assertEquals(0, result.page());
        assertEquals(50, result.size());
        assertEquals(0L, result.totalElements());
        assertEquals(0, result.totalPages());
    }

    @Test
    void shouldLoadRelatedTrackingNumbersWithSingleQuery() {
        final ShipmentSearchCriteria criteria = criteria(0, 50);
        final Shipment first = relatedShipment(1L, 11L);
        final Shipment second = relatedShipment(2L, 12L);
        final Shipment standalone = relatedShipment(3L, null);
        when(repository.list(criteria)).thenReturn(List.of(new ShipmentListEntry(first, null, false, null),
                new ShipmentListEntry(second, null, false, null), new ShipmentListEntry(standalone, null, false, null)));
        when(readModelRepository.findTrackingNumbers(List.of(new ShipmentId(11L), new ShipmentId(12L))))
                .thenReturn(Map.of(new ShipmentId(11L), new TrackingNumber("TRK-11"),
                        new ShipmentId(12L), new TrackingNumber("TRK-12")));

        final ShipmentPageResult result = queryPort.searchShipments(criteria);

        assertEquals(new TrackingNumber("TRK-11"), result.content().get(0).relatedTrackingNumber());
        assertEquals(new TrackingNumber("TRK-12"), result.content().get(1).relatedTrackingNumber());
        assertNull(result.content().get(2).relatedTrackingNumber());
        verify(readModelRepository, times(1)).findTrackingNumbers(any());
        verify(readModelRepository, never()).findById(any());
    }

    private Shipment relatedShipment(final Long shipmentId, final Long relatedShipmentId) {
        return Shipment.rehydrate(new ShipmentId(shipmentId), null, null, ShipmentStatus.CREATED, null,
                relatedShipmentId == null ? null : new ShipmentId(relatedShipmentId), null, null, null, false, false,
                null, new TrackingNumber("TRK-" + shipmentId), null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, 0L);
    }

    private ShipmentSearchCriteria criteria(final Integer page, final Integer size) {
        return new ShipmentSearchCriteria(null, null, List.of(), List.of(), null, null,
                null, null, null, null, null, null, null, page, size);
    }
}
