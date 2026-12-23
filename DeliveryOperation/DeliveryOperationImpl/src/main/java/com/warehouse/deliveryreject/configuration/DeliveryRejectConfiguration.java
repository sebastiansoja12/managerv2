package com.warehouse.deliveryreject.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreject.application.port.primary.DeliveryRejectPort;
import com.warehouse.deliveryreject.application.port.primary.DeliveryRejectPortImpl;
import com.warehouse.deliveryreject.application.port.secondary.DepartmentServicePort;
import com.warehouse.deliveryreject.application.port.secondary.RejectRepository;
import com.warehouse.deliveryreject.application.port.secondary.RejectShipmentServicePort;
import com.warehouse.deliveryreject.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreject.application.port.secondary.SupplierServicePort;
import com.warehouse.deliveryreject.application.service.DeliveryRejectConverterServiceImpl;
import com.warehouse.deliveryreject.domain.model.DeliveryRejectFactory;
import com.warehouse.deliveryreject.infrastructure.adapter.primary.DeliveryRejectAdapter;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.DepartmentServiceAdapter;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.RejectRepositoryImpl;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.RejectShipmentServiceAdapter;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.ShipmentIdentificationServiceAdapter;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.SupplierServiceAdapter;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.entity.RejectReasonEntity;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.mapper.RejectShipmentServiceMapper;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.supplier.api.SupplierApiService;

@Configuration
public class DeliveryRejectConfiguration {

    @Bean
    public DeliveryRejectService deliveryRejectService(final DeliveryRejectPort deliveryRejectPort) {
        return new DeliveryRejectAdapter(deliveryRejectPort);
    }

    @Bean
    public DeliveryRejectPort deliveryRejectPort(
            final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
            final DepartmentServicePort departmentServicePort,
            final SupplierServicePort supplierServicePort,
            final RejectRepository deliveryRejectRepository,
            final RejectShipmentServicePort rejectShipmentServicePort) {
        return new DeliveryRejectPortImpl(shipmentIdentificationServicePort, departmentServicePort,
                supplierServicePort, deliveryRejectRepository, rejectShipmentServicePort, new DeliveryRejectFactory(), new DeliveryRejectConverterServiceImpl());
    }

    @Bean("deliveryReject.shipmentIdentificationServicePort")
    public ShipmentIdentificationServicePort shipmentIdentificationServicePort(final ShipmentApiService shipmentApiService) {
        return new ShipmentIdentificationServiceAdapter(shipmentApiService);
    }

    @Bean
    public RejectShipmentServicePort rejectShipmentServicePort(final ShipmentApiService shipmentApiService,
                                                               final ProcessHubEventPublisher processHubEventPublisher) {
        return new RejectShipmentServiceAdapter(shipmentApiService, new RejectShipmentServiceMapper(),
                processHubEventPublisher);
    }

    @Bean
    public RejectRepository deliveryRejectRepository(
            final OperatorFilteredRepository<RejectReasonEntity> rejectReasonRepository) {
        return new RejectRepositoryImpl(rejectReasonRepository);
    }

    @Bean("deliveryReject.departmentServicePort")
    public DepartmentServicePort departmentServicePort(final DepartmentApiService departmentApiService) {
        return new DepartmentServiceAdapter(departmentApiService);
    }

    @Bean("deliveryReject.supplierServicePort")
    public SupplierServicePort supplierServicePort(final SupplierApiService supplierApiService) {
        return new SupplierServiceAdapter(supplierApiService);
    }
}
