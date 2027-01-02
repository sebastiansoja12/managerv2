package com.warehouse.logisticsassignment.configuration;

import com.warehouse.delivery.api.CourierWorkApiService;
import com.warehouse.delivery.api.DepartmentWorkloadApiService;
import com.warehouse.logisticsassignment.application.port.primary.CourierWorkPort;
import com.warehouse.logisticsassignment.application.port.primary.CourierWorkPortImpl;
import com.warehouse.logisticsassignment.application.port.primary.DepartmentWorkloadPort;
import com.warehouse.logisticsassignment.application.port.primary.DepartmentWorkloadPortImpl;
import com.warehouse.logisticsassignment.application.port.secondary.CourierWorkServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentWorkloadServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.application.service.DepartmentLoadCalculator;
import com.warehouse.logisticsassignment.domain.service.DepartmentCapacityBalancer;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.DeliveryDepartmentLifecycleParticipant;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.mapper.CourierWorkApiMapper;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.mapper.DeliveryReadModelResponseMapper;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.validator.CourierWorkRequestValidator;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.CourierWorkServiceAdapter;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.DepartmentCapacityServiceAdapter;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.DepartmentWorkloadServiceAdapter;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.ShipmentServiceAdapter;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper.CourierWorkMapper;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.DepartmentLifecycleParticipant;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class CourierWorkConfiguration {

    @Bean("logisticsAssignment.shipmentServicePort")
    public ShipmentServicePort shipmentServicePort(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        return new ShipmentServiceAdapter(shipmentLogisticsApiService);
    }

    @Bean
    public CourierWorkServicePort courierWorkServicePort(final CourierWorkApiService courierWorkApiService) {
        return new CourierWorkServiceAdapter(courierWorkApiService, new CourierWorkMapper());
    }

    @Bean
    public CourierWorkPort courierWorkPort(
            final CourierWorkServicePort courierWorkServicePort,
            @Qualifier("logisticsAssignment.shipmentServicePort") final ShipmentServicePort shipmentServicePort) {
        return new CourierWorkPortImpl(courierWorkServicePort, shipmentServicePort, Clock.systemDefaultZone());
    }

    @Bean
    public DepartmentWorkloadServicePort departmentWorkloadServicePort(
            final DepartmentWorkloadApiService departmentWorkloadApiService) {
        return new DepartmentWorkloadServiceAdapter(departmentWorkloadApiService);
    }

    @Bean
    public CourierWorkApiMapper courierWorkApiMapper() {
        return new CourierWorkApiMapper();
    }

    @Bean
    public CourierWorkRequestValidator courierWorkRequestValidator() {
        return new CourierWorkRequestValidator();
    }

    @Bean
    public DeliveryReadModelResponseMapper deliveryReadModelResponseMapper() {
        return new DeliveryReadModelResponseMapper();
    }

    @Bean
    public DepartmentCapacityServicePort departmentCapacityServicePort(
            final TenantConfigurationApiService tenantConfigurationApiService,
            final DepartmentApiService departmentApiService) {
        return new DepartmentCapacityServiceAdapter(tenantConfigurationApiService, departmentApiService);
    }

    @Bean
    public DepartmentLoadCalculator departmentLoadCalculator(
            final DepartmentWorkloadServicePort departmentWorkloadServicePort,
            final DepartmentCapacityServicePort departmentCapacityServicePort) {
        return new DepartmentLoadCalculator(departmentWorkloadServicePort, departmentCapacityServicePort,
                new DepartmentCapacityBalancer(), Clock.systemDefaultZone());
    }

    @Bean
    public DepartmentWorkloadPort departmentWorkloadPort(
            final DepartmentWorkloadServicePort departmentWorkloadServicePort,
            final DepartmentLoadCalculator departmentLoadCalculator) {
        return new DepartmentWorkloadPortImpl(departmentWorkloadServicePort, departmentLoadCalculator);
    }

    @Bean
    public DepartmentLifecycleParticipant deliveryDepartmentLifecycleParticipant(
            final DepartmentWorkloadPort departmentWorkloadPort) {
        return new DeliveryDepartmentLifecycleParticipant(departmentWorkloadPort);
    }
}
