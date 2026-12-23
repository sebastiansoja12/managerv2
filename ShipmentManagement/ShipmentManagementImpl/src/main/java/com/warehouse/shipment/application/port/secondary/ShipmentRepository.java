package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.ShipmentOwnerContext;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ShipmentRepository {

    void createOrUpdate(final Shipment shipment);

    Shipment findById(final ShipmentId shipmentId);

    boolean exists(final ShipmentId shipmentId);

    Optional<Shipment> findByExternalId(final ExternalId<String> externalId);

    Optional<ShipmentId> findIdByExternalId(final ExternalId<String> externalId);

    Optional<Shipment> findSourceShipment(final Shipment derivedShipment);

    Shipment findByTrackingNumber(final TrackingNumber trackingNumber);

    Optional<Shipment> findByPriceQuoteId(final PriceQuoteId priceQuoteId);

    Optional<OperatorId> findOperatorIdByTrackingNumber(final TrackingNumber trackingNumber);

    List<Shipment> findAll();

    List<Shipment> findAllByIds(final Collection<ShipmentId> shipmentIds);

    Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds);

    List<Shipment> findAllByTrackingNumbers(final Collection<TrackingNumber> trackingNumbers);

    List<Shipment> findAllCreatedBetween(final LocalDateTime createdFromInclusive,
                                         final LocalDateTime createdToExclusive);

    boolean existsAny();

    ShipmentOwnerContext findContext(final TrackingNumber trackingNumber);
}
