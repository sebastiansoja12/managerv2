package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsassignment.application.port.secondary.CourierServicePort;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.DeliveryAreaCourierDto;

import java.util.List;
import java.util.stream.Collectors;

public class CourierServiceAdapter implements CourierServicePort {

    private final SupplierApiService supplierApiService;

    private final SupplierConfigurationApiService supplierConfigurationApiService;

    public CourierServiceAdapter(final SupplierApiService supplierApiService,
                                 final SupplierConfigurationApiService supplierConfigurationApiService) {
        this.supplierApiService = supplierApiService;
        this.supplierConfigurationApiService = supplierConfigurationApiService;
    }

    @Override
    public List<Courier> findCouriers(final DepartmentId departmentId) {
        return this.supplierApiService.findDeliveryAreaCouriers(departmentId).stream()
                .flatMap(courier -> this.supplierConfigurationApiService.findBySupplierId(courier.supplierId())
                        .filter(configuration -> configuration.isEnabled(SupplierSetting.AUTO_ASSIGN_SHIPMENTS_BY_AREA))
                        .map(configuration -> toCourier(courier, configuration.maxShipmentsPerRoute()))
                        .stream())
                .toList();
    }

    private Courier toCourier(final DeliveryAreaCourierDto courier, final Integer maxShipmentsPerRoute) {
        return new Courier(courier.supplierId(), courier.vehicleId(),
                courier.postalCodes().stream()
                        .map(String::trim)
                        .collect(Collectors.toUnmodifiableSet()),
                maxShipmentsPerRoute);
    }
}
