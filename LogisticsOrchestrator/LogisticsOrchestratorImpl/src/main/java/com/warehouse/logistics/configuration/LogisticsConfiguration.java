package com.warehouse.logistics.configuration;

import com.warehouse.logistics.application.port.primary.DepartmentValidatorPort;
import com.warehouse.logistics.application.port.primary.DepartmentValidatorPortImpl;
import com.warehouse.logistics.application.port.primary.DeviceAgentPort;
import com.warehouse.logistics.application.port.primary.DeviceAgentPortImpl;
import com.warehouse.logistics.application.port.primary.DeviceValidatorPort;
import com.warehouse.logistics.application.port.primary.DeviceValidatorPortImpl;
import com.warehouse.logistics.application.port.primary.PalletScanPort;
import com.warehouse.logistics.application.port.primary.PalletScanPortImpl;
import com.warehouse.logistics.application.port.primary.ProcessInitializerPort;
import com.warehouse.logistics.application.port.primary.ProcessInitializerPortImpl;
import com.warehouse.logistics.application.port.primary.ShipmentAcceptPort;
import com.warehouse.logistics.application.port.primary.ShipmentAcceptPortImpl;
import com.warehouse.logistics.application.port.primary.ShipmentCollectPort;
import com.warehouse.logistics.application.port.primary.ShipmentCollectPortImpl;
import com.warehouse.logistics.application.port.primary.ShipmentHandoverPort;
import com.warehouse.logistics.application.port.primary.ShipmentHandoverPortImpl;
import com.warehouse.logistics.application.port.primary.ShipmentIdentificationPort;
import com.warehouse.logistics.application.port.primary.ShipmentIdentificationPortImpl;
import com.warehouse.logistics.application.port.primary.SupplierValidatorPort;
import com.warehouse.logistics.application.port.primary.SupplierValidatorPortImpl;
import com.warehouse.logistics.application.port.secondary.DeliveryCollectServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryHandoverServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryAttemptServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.DepartmentServicePort;
import com.warehouse.logistics.application.port.secondary.CurrentUserServicePort;
import com.warehouse.logistics.application.port.secondary.DeviceAgentServicePort;
import com.warehouse.logistics.domain.validator.TrackingNumberValidator;
import com.warehouse.logistics.infrastructure.adapter.secondary.CurrentUserServiceAdapter;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.logistics.application.port.secondary.PalletScanServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierRepository;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.logistics.application.service.LogisticsService;
import com.warehouse.logistics.application.service.LogisticsServiceImpl;
import com.warehouse.logistics.infrastructure.adapter.primary.DeviceAccessValidatorAspect;
import com.warehouse.logistics.infrastructure.adapter.primary.DeviceContextAuthenticator;
import com.warehouse.logistics.infrastructure.adapter.primary.DeviceTypeResolver;
import com.warehouse.logistics.infrastructure.adapter.primary.LoggingSoapEndpointExceptionResolver;
import com.warehouse.logistics.infrastructure.adapter.primary.LogisticsProcessFinishAspect;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.AcceptMapper;
import com.warehouse.logistics.application.port.primary.ShipmentOutForDeliveryPort;
import com.warehouse.logistics.application.port.primary.ShipmentOutForDeliveryPortImpl;
import com.warehouse.logistics.application.port.secondary.ShipmentOutForDeliveryServicePort;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;
import com.warehouse.logistics.application.service.CollectAssignmentValidator;
import com.warehouse.logistics.application.service.ShipmentCollectValidationService;
import com.warehouse.logistics.application.service.ShipmentReturnDispatcher;
import com.warehouse.logistics.application.service.ShipmentOutForDeliveryDispatcher;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.OutForDeliveryMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.ShipmentOutForDeliveryServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.CollectMapper;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.HandoverMapper;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.PalletScanMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryCollectServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.ShipmentAcceptServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryHandoverServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryAttemptServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DepartmentServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeviceAgentServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.PalletScanServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.ProcessHubServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.ShipmentIdentificationServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.SupplierReadRepository;
import com.warehouse.logistics.infrastructure.adapter.secondary.SupplierRepositoryImpl;
import com.warehouse.logistics.infrastructure.adapter.secondary.SupplierServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.TenantConfigurationServiceAdapter;
import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.logistics.application.port.primary.ShipmentMissedPort;
import com.warehouse.logistics.application.port.primary.ShipmentMissedPortImpl;
import com.warehouse.logistics.application.port.primary.ShipmentRejectPort;
import com.warehouse.logistics.application.port.primary.ShipmentRejectPortImpl;
import com.warehouse.logistics.application.port.primary.ShipmentReturnPort;
import com.warehouse.logistics.application.port.primary.ShipmentReturnPortImpl;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessExecutor;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalRequestLogFormatter;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.AcceptHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.CollectHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.HandoverHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.MissedHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.OutForDeliveryHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.PalletScanHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.PalletUnloadHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.RejectHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.ReturnHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.ShipmentTrackingNumberResolver;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.MissedMapper;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.RejectMapper;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.ReturnMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryMissedServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryRejectServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.DeliveryReturnServiceAdapter;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryCollectDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryHandoverDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryMissedDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectRequestMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectResponseMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryReturnDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeviceInformationDtoMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionOperations;

import com.warehouse.auth.UserApiService;
import com.warehouse.deliverycollect.api.DeliveryCollectApiService;
import com.warehouse.deliveryhandover.api.DeliveryHandoverApiService;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.palletmanagement.api.PalletApiService;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.process.ProcessHubApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.DeviceEventPublisher;
import com.warehouse.xmlconverter.ObjectConvertToStringService;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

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
	public LogisticsService logisticsService(final DeliveryAttemptServicePort deliveryAttemptServicePort,
                                             final DepartmentServicePort departmentServicePort,
                                             final TenantContextProvider tenantContextProvider) {
		return new LogisticsServiceImpl(deliveryAttemptServicePort, departmentServicePort, tenantContextProvider);
	}

    @Bean("logistics.deliveryAttemptServicePort")
    public DeliveryAttemptServicePort deliveryAttemptServicePort(final DeliveryApiService deliveryApiService) {
        return new DeliveryAttemptServiceAdapter(deliveryApiService);
    }

    @Bean("logistics.deliveryServicePort")
    public DeliveryServicePort deliveryServicePort(final DeliveryApiService deliveryApiService,
                                                   final ShipmentLogisticsApiService shipmentLogisticsApiService,
                                                   final IntegrationEventPublisher integrationEventPublisher,
                                                   final TransactionOperations transactionOperations) {
        return new DeliveryServiceAdapter(deliveryApiService, shipmentLogisticsApiService, integrationEventPublisher,
                transactionOperations);
    }

    @Bean
    public SupplierValidatorPort supplierValidatorPort(final SupplierRepository supplierRepository) {
        return new SupplierValidatorPortImpl(supplierRepository);
    }

    @Bean("logistics.supplierRepository")
    public SupplierRepository supplierRepository(final SupplierReadRepository repository) {
        return new SupplierRepositoryImpl(repository);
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
                                                 final ProcessHubServicePort processHubServicePort) {
        return new ShipmentAcceptPortImpl(shipmentAcceptServicePort, processHubServicePort);
    }

    @Bean
    public ShipmentAcceptServicePort shipmentAcceptServicePort(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        return new ShipmentAcceptServiceAdapter(shipmentLogisticsApiService);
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
                                                               final DeviceInformationDtoMapper deviceInformationDtoMapper) {
        return new DeliveryRejectServiceAdapter(deliveryRejectService,
                new DeliveryRejectRequestMapper(deviceInformationDtoMapper), new DeliveryRejectResponseMapper());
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
