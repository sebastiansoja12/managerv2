package com.warehouse.logisticsdelivery.application.port.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryTarget;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.Optional;

public interface DeliveryRepository {

    Optional<Delivery> findById(final DeliveryId deliveryId);

    Optional<Delivery> findCurrentByTargetAndType(final DeliveryTarget target, final DeliveryType type);

    Optional<Delivery> findActiveByTargetAndType(final DeliveryTarget target, final DeliveryType type);

    List<Delivery> findRecent(final int offset, final int limit);

    List<Delivery> findByDepartment(final DepartmentId departmentId, final int offset, final int limit);

    List<Delivery> findBySupplier(final SupplierId supplierId, final int offset, final int limit);

    List<Delivery> findCollectedBy(final SupplierId supplierId, final int offset, final int limit);

    List<Delivery> findAllCreatedBetween(final LocalDateTime createdFromInclusive,
                                         final LocalDateTime createdToExclusive);

    List<Delivery> findByTarget(final DeliveryTarget target);

    List<Delivery> findReplacedBy(final DeliveryId replacingDeliveryId);

    Set<String> findTargetIdsWithCurrentDelivery(final DeliveryTargetType targetType,
                                                 final Collection<String> targetIds,
                                                 final DeliveryType type);

    long countCreatedForDestinationBetween(final DepartmentId departmentId,
                                           final LocalDateTime createdFromInclusive,
                                           final LocalDateTime createdToExclusive);

    long countActiveByDepartment(final DepartmentId departmentId);

    List<Delivery> findActiveByDepartment(final DepartmentId departmentId);

    List<AwaitingCourierDelivery> findAwaitingCourier(final AwaitingCourierQuery query);

    boolean assignCourier(final Delivery delivery);

    long countActiveBySupplier(final SupplierId supplierId);

    void createOrUpdate(final Delivery delivery);
}
