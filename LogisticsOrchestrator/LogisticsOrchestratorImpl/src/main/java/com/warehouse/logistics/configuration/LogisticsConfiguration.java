package com.warehouse.logistics.configuration;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.deliverycollect.api.DeliveryCollectApiService;
import com.warehouse.deliveryhandover.api.DeliveryHandoverApiService;
import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.logistics.application.port.primary.*;
import com.warehouse.logistics.application.port.secondary.*;
import com.warehouse.logistics.application.service.*;
import com.warehouse.logistics.domain.validator.TrackingNumberValidator;
import com.warehouse.logistics.infrastructure.adapter.primary.*;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.*;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.*;
import com.warehouse.logistics.infrastructure.adapter.secondary.*;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.*;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.palletmanagement.api.PalletApiService;
import com.warehouse.process.ProcessHubApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.DeviceEventPublisher;
import com.warehouse.xmlconverter.ObjectConvertToStringService;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LogisticsConfiguration {

    @Bean
    public DeviceValidatorPort deviceValidatorPort(final DeviceAgentServicePort deviceAgentServicePort,
                                                   final CurrentUserServicePort currentUserServicePort) {
        return new DeviceValidatorPortImpl(deviceAgentServicePort, currentUserServicePort);
    }

    @Bean("logistics.currentUserServicePort")
    public CurrentUserServicePort currentUserServicePort(final CurrentUserApiService currentUserApiService) {
        return new CurrentUserServiceAdapter(currentUserApiService);
    }

    @Bean
    public DeviceAgentServicePort deviceValidatorServicePort(final DeviceEventPublisher deviceEventPublisher,
                                                             final ProcessHubEventPublisher processHubEventPublisher) {
        return new DeviceAgentServiceAdapter(deviceEventPublisher, processHubEventPublisher);
    }

    @Bean
    public DeviceAgentPort deviceAgentPort(final DeviceAgentServicePort deviceAgentServicePort) {
        return new DeviceAgentPortImpl(deviceAgentServicePort);
    }

    @Bean
    public DeviceContextAuthenticator deviceContextAuthenticator(final DeviceApiService deviceApiService) {
        return new DeviceContextAuthenticator(deviceApiService);
    }

    @Bean
    public DeviceTypeResolver deviceTypeResolver() {
        return new DeviceTypeResolver();
    }

    @Bean
    public DeviceAccessValidatorAspect deviceAccessValidatorAspect(
            final DeviceContextAuthenticator deviceContextAuthenticator,
            final DeviceTypeResolver deviceTypeResolver) {
        return new DeviceAccessValidatorAspect(deviceContextAuthenticator, deviceTypeResolver);
    }

    @Bean
    public LogisticsProcessFinishAspect terminalResponseProcessFinishAspect(
            final ProcessHubEventPublisher processHubEventPublisher) {
        return new LogisticsProcessFinishAspect(processHubEventPublisher);
    }

    @Bean
    public LoggingSoapEndpointExceptionResolver loggingSoapEndpointExceptionResolver() {
        return new LoggingSoapEndpointExceptionResolver();
    }

    @Bean
    public ProcessInitializerPort processInitializerPort(final ProcessHubServicePort processHubServicePort) {
        return new ProcessInitializerPortImpl(processHubServicePort);
    }

    @Bean
    public XmlToStringService xmlToStringService() {
        return new XmlToStringServiceImpl();
    }

    @Bean
    public ProcessHubServicePort processHubServicePort(final ProcessHubApiService processHubApiService,
                                                       final UserApiService userApiService,
                                                       final ProcessHubEventPublisher processHubEventPublisher) {
        return new ProcessHubServiceAdapter(processHubApiService, userApiService, processHubEventPublisher);
    }

	@Bean
	public LogisticsService logisticsService(final DeliveryServicePort deliveryServicePort,
                                             final DepartmentServicePort departmentServicePort,
                                             final TenantContextProvider tenantContextProvider) {
		return new LogisticsServiceImpl(deliveryServicePort, departmentServicePort, tenantContextProvider);
	}

    @Bean("logistics.deliveryServicePort")
    public DeliveryServicePort deliveryServicePort(final DeliveryApiService deliveryApiService,
                                                   final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        return new DeliveryServiceAdapter(deliveryApiService, shipmentLogisticsApiService);
    }

    @Bean
    public DepartmentValidatorPort departmentValidatorPort(final DepartmentServicePort departmentServicePort) {
        return new DepartmentValidatorPortImpl(departmentServicePort);
    }

    @Bean("logistics.departmentServicePort")
    public DepartmentServicePort departmentServicePort(final DepartmentApiService departmentApiService) {
        return new DepartmentServiceAdapter(departmentApiService);
    }

    @Bean
    public PalletScanMapper palletScanMapper() {
        return new PalletScanMapper();
    }

    @Bean
    public PalletScanPort palletScanPort(final PalletScanServicePort palletScanServicePort) {
        return new PalletScanPortImpl(palletScanServicePort);
    }

    @Bean
    public PalletScanServicePort palletScanServicePort(final PalletApiService palletApiService,
                                                       final ProcessHubEventPublisher processHubEventPublisher) {
        return new PalletScanServiceAdapter(palletApiService, processHubEventPublisher);
    }

    @Bean
    public CollectMapper collectMapper() {
        return new CollectMapper();
    }

    @Bean
    public ShipmentCollectDispatcher shipmentCollectDispatcher(
            final DeliveryCollectServicePort deliveryCollectServicePort,
            final DeliveryServicePort deliveryServicePort,
            final ProcessHubServicePort processHubServicePort,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new ShipmentCollectDispatcher(deliveryCollectServicePort, deliveryServicePort, processHubServicePort,
                objectConvertToStringService);
    }

    @Bean
    public ShipmentCollectPort shipmentCollectPort(final ShipmentCollectDispatcher shipmentCollectDispatcher,
                                                   final SupplierServicePort supplierServicePort,
                                                   final DeliveryServicePort deliveryServicePort,
                                                   final TenantConfigurationServicePort tenantConfigurationServicePort) {
        return new ShipmentCollectPortImpl(shipmentCollectDispatcher, supplierServicePort,
                new ShipmentCollectValidationService(new TrackingNumberValidator(),
                        new CollectAssignmentValidator(deliveryServicePort, supplierServicePort,
                                tenantConfigurationServicePort)));
    }

    @Bean("logistics.tenantConfigurationServicePort")
    public TenantConfigurationServicePort tenantConfigurationServicePort(
            final TenantConfigurationApiService tenantConfigurationApiService) {
        return new TenantConfigurationServiceAdapter(tenantConfigurationApiService);
    }

    @Bean
    public SupplierServicePort supplierServicePort(final SupplierApiService supplierApiService,
                                                   final SupplierConfigurationApiService supplierConfigurationApiService,
                                                   final TenantContextProvider tenantContextProvider) {
        return new SupplierServiceAdapter(supplierApiService, supplierConfigurationApiService, tenantContextProvider);
    }

    @Bean
    public DeliveryCollectServicePort deliveryCollectServicePort(final DeliveryCollectApiService deliveryCollectApiService) {
        return new DeliveryCollectServiceAdapter(deliveryCollectApiService, new DeliveryCollectDtoMapper());
    }

    @Bean
    public AcceptMapper acceptMapper() {
        return new AcceptMapper();
    }

    @Bean
    public ShipmentAcceptPort shipmentAcceptPort(final ShipmentAcceptServicePort shipmentAcceptServicePort,
                                                 final ProcessHubServicePort processHubServicePort,
                                                 final SupplierServicePort supplierServicePort) {
        return new ShipmentAcceptPortImpl(shipmentAcceptServicePort, processHubServicePort, supplierServicePort);
    }

    @Bean
    public ShipmentAcceptServicePort shipmentAcceptServicePort(
            final ShipmentLogisticsApiService shipmentLogisticsApiService,
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new ShipmentAcceptServiceAdapter(shipmentLogisticsApiService, processHubEventPublisher,
                objectConvertToStringService);
    }

    @Bean
    public OutForDeliveryMapper outForDeliveryMapper() {
        return new OutForDeliveryMapper();
    }

    @Bean
    public ShipmentOutForDeliveryServicePort shipmentOutForDeliveryServicePort(
            final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        return new ShipmentOutForDeliveryServiceAdapter(shipmentLogisticsApiService);
    }

    @Bean
    public ShipmentOutForDeliveryDispatcher shipmentOutForDeliveryDispatcher(
            final ShipmentOutForDeliveryServicePort shipmentOutForDeliveryServicePort,
            final DeliveryServicePort deliveryServicePort,
            final ProcessHubServicePort processHubServicePort,
            final DeliveryMissedServicePort deliveryMissedServicePort) {
        return new ShipmentOutForDeliveryDispatcher(shipmentOutForDeliveryServicePort, deliveryServicePort,
                processHubServicePort, deliveryMissedServicePort);
    }

    @Bean
    public ShipmentOutForDeliveryPort shipmentOutForDeliveryPort(
            final SupplierServicePort supplierServicePort,
            final ShipmentOutForDeliveryDispatcher shipmentOutForDeliveryDispatcher) {
        return new ShipmentOutForDeliveryPortImpl(supplierServicePort, shipmentOutForDeliveryDispatcher);
    }

    @Bean
    public HandoverMapper handoverMapper() {
        return new HandoverMapper();
    }

    @Bean
    public ShipmentHandoverPort shipmentHandoverPort(
            final DeliveryHandoverServicePort deliveryHandoverServicePort) {
        return new ShipmentHandoverPortImpl(deliveryHandoverServicePort);
    }

    @Bean
    public ShipmentIdentificationPort shipmentIdentificationPort(
            final ShipmentIdentificationServicePort shipmentIdentificationServicePort) {
        return new ShipmentIdentificationPortImpl(shipmentIdentificationServicePort);
    }

    @Bean
    public ShipmentIdentificationServicePort shipmentIdentificationServicePort(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        return new ShipmentIdentificationServiceAdapter(shipmentLogisticsApiService);
    }

    @Bean
    public DeliveryHandoverServicePort deliveryHandoverServicePort(
            final DeliveryHandoverApiService deliveryHandoverApiService) {
        return new DeliveryHandoverServiceAdapter(deliveryHandoverApiService, new DeliveryHandoverDtoMapper());
    }

    @Bean
    public TerminalProcessExecutor terminalProcessExecutor(final ProcessInitializerPort processInitializerPort,
                                                           final DeviceValidatorPort deviceValidatorPort,
                                                           final DeviceAgentPort deviceAgentPort,
                                                           final ProcessHubEventPublisher processHubEventPublisher,
                                                           final XmlToStringService xmlToStringService,
                                                           final TerminalRequestLogFormatter terminalRequestLogFormatter) {
        return new TerminalProcessExecutor(processInitializerPort, deviceValidatorPort, deviceAgentPort,
                processHubEventPublisher, xmlToStringService, terminalRequestLogFormatter);
    }

    @Bean
    public TerminalRequestLogFormatter terminalRequestLogFormatter(final XmlToStringService xmlToStringService) {
        return new TerminalRequestLogFormatter(xmlToStringService);
    }

    @Bean
    public AcceptHandler acceptHandler(final ShipmentAcceptPort shipmentAcceptPort, final AcceptMapper acceptMapper) {
        return new AcceptHandler(shipmentAcceptPort, acceptMapper);
    }

    @Bean
    public CollectHandler collectHandler(final ShipmentCollectPort shipmentCollectPort,
                                         final CollectMapper collectMapper) {
        return new CollectHandler(shipmentCollectPort, collectMapper);
    }

    @Bean
    public HandoverHandler handoverHandler(final ShipmentHandoverPort shipmentHandoverPort,
                                           final HandoverMapper handoverMapper) {
        return new HandoverHandler(shipmentHandoverPort, handoverMapper);
    }

    @Bean
    public OutForDeliveryHandler outForDeliveryHandler(final ShipmentOutForDeliveryPort shipmentOutForDeliveryPort,
                                                       final OutForDeliveryMapper outForDeliveryMapper) {
        return new OutForDeliveryHandler(shipmentOutForDeliveryPort, outForDeliveryMapper);
    }

    @Bean
    public ShipmentTrackingNumberResolver shipmentTrackingNumberResolver(
            final ShipmentIdentificationPort shipmentIdentificationPort) {
        return new ShipmentTrackingNumberResolver(shipmentIdentificationPort);
    }

    @Bean
    public PalletScanHandler palletScanHandler(final PalletScanPort palletScanPort,
                                               final PalletScanMapper palletScanMapper,
                                               final ShipmentTrackingNumberResolver shipmentTrackingNumberResolver) {
        return new PalletScanHandler(palletScanPort, palletScanMapper, shipmentTrackingNumberResolver);
    }

    @Bean
    public PalletUnloadHandler palletUnloadHandler(final PalletScanPort palletScanPort,
                                                   final PalletScanMapper palletScanMapper,
                                                   final ShipmentTrackingNumberResolver shipmentTrackingNumberResolver) {
        return new PalletUnloadHandler(palletScanPort, palletScanMapper, shipmentTrackingNumberResolver);
    }

    @Bean
    public RejectMapper rejectMapper() {
        return new RejectMapper();
    }

    @Bean
    public ReturnMapper returnMapper() {
        return new ReturnMapper();
    }

    @Bean
    public MissedMapper missedMapper() {
        return new MissedMapper();
    }

    @Bean
    public RejectHandler rejectHandler(final ShipmentRejectPort shipmentRejectPort, final RejectMapper rejectMapper) {
        return new RejectHandler(shipmentRejectPort, rejectMapper);
    }

    @Bean
    public ReturnHandler returnHandler(final ShipmentReturnPort shipmentReturnPort, final ReturnMapper returnMapper) {
        return new ReturnHandler(shipmentReturnPort, returnMapper);
    }

    @Bean
    public MissedHandler missedHandler(final ShipmentMissedPort shipmentMissedPort, final MissedMapper missedMapper) {
        return new MissedHandler(shipmentMissedPort, missedMapper);
    }

    @Bean
    public ShipmentRejectPort shipmentRejectPort(final DeliveryRejectServicePort deliveryRejectServicePort,
                                                 final LogisticsService logisticsService) {
        return new ShipmentRejectPortImpl(deliveryRejectServicePort, logisticsService);
    }

    @Bean
    public ShipmentReturnPort shipmentReturnPort(final ShipmentReturnDispatcher shipmentReturnDispatcher,
                                                 final LogisticsService logisticsService) {
        return new ShipmentReturnPortImpl(shipmentReturnDispatcher, logisticsService);
    }

    @Bean
    public ShipmentReturnDispatcher shipmentReturnDispatcher(final DeliveryReturnServicePort deliveryReturnServicePort) {
        return new ShipmentReturnDispatcher(deliveryReturnServicePort);
    }

    @Bean
    public ShipmentMissedPort shipmentMissedPort(final DeliveryMissedServicePort deliveryMissedServicePort) {
        return new ShipmentMissedPortImpl(deliveryMissedServicePort);
    }

    @Bean
    public DeviceInformationDtoMapper deviceInformationDtoMapper() {
        return new DeviceInformationDtoMapper();
    }

    @Bean
    public DeliveryRejectServicePort deliveryRejectServicePort(final DeliveryRejectService deliveryRejectService,
                                                               final DeviceInformationDtoMapper deviceInformationDtoMapper,
                                                               final ProcessHubEventPublisher processHubEventPublisher,
                                                               final XmlToStringService xmlToStringService) {
        return new DeliveryRejectServiceAdapter(deliveryRejectService,
                new DeliveryRejectDtoMapper(deviceInformationDtoMapper), processHubEventPublisher, xmlToStringService);
    }

    @Bean
    public DeliveryReturnServicePort deliveryReturnServicePort(final DeliveryReturnService deliveryReturnService,
                                                               final DeviceInformationDtoMapper deviceInformationDtoMapper,
                                                               final ProcessHubEventPublisher processHubEventPublisher,
                                                               final XmlToStringService xmlToStringService) {
        return new DeliveryReturnServiceAdapter(deliveryReturnService,
                new DeliveryReturnDtoMapper(deviceInformationDtoMapper), processHubEventPublisher, xmlToStringService);
    }

    @Bean
    public DeliveryMissedServicePort deliveryMissedServicePort(final DeliveryMissedService deliveryMissedService,
                                                               final DeviceInformationDtoMapper deviceInformationDtoMapper,
                                                               final ProcessHubEventPublisher processHubEventPublisher,
                                                               final XmlToStringService xmlToStringService) {
        return new DeliveryMissedServiceAdapter(deliveryMissedService,
                new DeliveryMissedDtoMapper(deviceInformationDtoMapper), processHubEventPublisher, xmlToStringService);
    }
}
