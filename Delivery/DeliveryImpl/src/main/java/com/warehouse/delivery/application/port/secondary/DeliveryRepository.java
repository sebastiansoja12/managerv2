package com.warehouse.delivery.application.port.secondary;

import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DeliveryRepository {

    Optional<Delivery> findById(final DeliveryId deliveryId);

    Optional<Delivery> findActiveByTarget(final DeliveryTarget target);

    List<Delivery> findByTarget(final DeliveryTarget target);

    List<Delivery> findRecent(final int offset, final int limit);

    List<Delivery> findByDepartment(final DepartmentId departmentId, final int offset, final int limit);

    List<Delivery> findBySupplier(final SupplierId supplierId, final int offset, final int limit);

    List<Delivery> findCollectedBy(final SupplierId supplierId, final int offset, final int limit);

    List<Delivery> findActiveByDepartment(final DepartmentId departmentId);

    List<Delivery> findAllCreatedBetween(final LocalDateTime createdFromInclusive,
                                         final LocalDateTime createdToExclusive);

    Set<String> findTargetIdsWithCurrentDelivery(final DeliveryTargetType targetType,
                                                 final Collection<String> targetIds);

    long countCreatedForDestinationBetween(final DepartmentId departmentId,
                                           final LocalDateTime createdFromInclusive,
                                           final LocalDateTime createdToExclusive);

    long countActiveByDepartment(final DepartmentId departmentId);

    long countActiveBySupplier(final SupplierId supplierId);

    List<AwaitingCourierDelivery> findAwaitingCourier(final AwaitingCourierQuery query);

    boolean assignCourier(final Delivery delivery);

    void createOrUpdate(final Delivery delivery);
}
