package com.warehouse.shipment.configuration;

import com.warehouse.returning.api.ReturningApiService;

import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.http.converter.autoconfigure.ClientHttpMessageConvertersCustomizer;
import org.springframework.cloud.openfeign.support.FeignHttpMessageConverters;
import org.springframework.cloud.openfeign.support.HttpMessageConverterCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.ObjectMapper;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.commonassets.searchobject.SpecificationRepository;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.DepartmentCapacityApiService;
import com.warehouse.mail.infrastructure.adapter.primary.event.NotificationEventPublisher;
import com.warehouse.billing.api.BillingCustomerApiService;
import com.warehouse.billing.api.PriceQuoteApiService;
import com.warehouse.shipment.domain.service.ShipmentFeatureValidationService;
import com.warehouse.shipment.application.port.primary.ShipmentCustomerPort;
import com.warehouse.shipment.application.port.primary.ShipmentCustomerPortImpl;
import com.warehouse.shipment.application.port.secondary.BillingCustomerServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentActorServicePort;
import com.warehouse.shipment.infrastructure.adapter.secondary.BillingCustomerServiceAdapter;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.pickuppoint.api.PickupPointApiService;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.ShipmentQueryPort;
import com.warehouse.shipment.application.port.primary.ShipmentQueryPortImpl;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFactory;
import com.warehouse.shipment.domain.vo.ShipmentListEntry;
import com.warehouse.shipment.domain.vo.ShipmentSearchCriteria;
import com.warehouse.shipment.application.port.primary.ShipmentPortImpl;
import com.warehouse.shipment.application.port.primary.ShipmentReadModelSyncPort;
import com.warehouse.shipment.application.port.secondary.*;
import com.warehouse.shipment.application.service.*;
import com.warehouse.shipment.application.service.delivery.*;
import com.warehouse.shipment.application.service.status.*;
import com.warehouse.shipment.domain.service.*;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.shipment.infrastructure.ShipmentStatisticsApiService;
import com.warehouse.shipment.infrastructure.adapter.primary.ShipmentStatisticsApiServiceAdapter;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentStatisticsApiMapper;
import com.warehouse.shipment.application.port.primary.ShipmentStatisticsPort;
import com.warehouse.shipment.application.port.primary.ShipmentStatisticsPortImpl;
import com.warehouse.shipment.application.port.secondary.ShipmentStatisticsRepository;
import com.warehouse.shipment.infrastructure.adapter.primary.ShipmentApiServiceAdapter;
import com.warehouse.shipment.infrastructure.adapter.primary.ShipmentLogisticsApiServiceAdapter;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentResponseMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidator;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidatorImpl;
import com.warehouse.shipment.infrastructure.adapter.secondary.*;
import com.warehouse.shipment.infrastructure.adapter.secondary.entity.ShipmentEntity;
import com.warehouse.shipment.infrastructure.adapter.secondary.entity.ShipmentReadEntity;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.OperatorShipmentConfigurationMapper;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentPersistenceMapper;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.DestinationDepartmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentPricingRequestMapper;
import com.warehouse.tools.routelog.RouteTrackerLogProperties;
import com.warehouse.geocoding.api.PostalCodeService;

import java.time.Clock;
import java.util.List;
import com.warehouse.geocoding.api.GeocodingCoordinatesService;
import com.warehouse.organisationstructure.deliveryarea.api.DeliveryAreaApiService;
import com.warehouse.shipment.infrastructure.adapter.secondary.DepartmentCapacityServiceAdapter;
import com.warehouse.shipment.infrastructure.adapter.secondary.DestinationDepartmentResolverAdapter;
import com.warehouse.voronoi.VoronoiService;
import com.warehouse.shipment.infrastructure.ShipmentManagementApiService;
import com.warehouse.shipment.infrastructure.adapter.primary.ShipmentManagementApiServiceAdapter;

@Configuration
public class ShipmentConfiguration {

	private final LoggerFactory LOGGER_FACTORY = new LoggerFactoryImpl();

	@Bean
	public NotificationCreatorProvider notificationCreatorService() {
		return new NotificationCreatorProviderImpl();
	}

	@Bean(name = "shipment.departmentRepository")
	public DepartmentRepository departmentRepository(final DepartmentReadRepository repository) {
		return new DepartmentRepositoryImpl(repository);
	}

	@Bean
	public DepartmentCountryAvailabilityService countryServiceAvailabilityService(final DepartmentServicePort departmentServicePort) {
		return new DepartmentCountryAvailabilityServiceImpl(departmentServicePort);
	}

	@Bean
	public PostalCodeServicePort postalCodeServicePort(final PostalCodeService postalCodeService) {
		return new PostalCodeServiceAdapter(postalCodeService);
	}

	@Bean
	public CountryDetermineServicePort countryDetermineServicePort() {
		return new CountryDetermineServiceAdapter();
	}

	@Bean
	public ReturningServicePort returningServicePort(@Lazy final ReturningApiService returningApiService) {
		return new ReturningServiceClient(returningApiService);
	}

	@Bean
	public ShipmentResultFactory shipmentResultFactory(final DepartmentServicePort departmentServicePort,
												 final RouteLogService routeLogService,
												 final ReturningServicePort returningServicePort,
												 final ShipmentReadModelRepository shipmentReadModelRepository) {
		return new ShipmentResultFactory(departmentServicePort, routeLogService, returningServicePort,
				shipmentReadModelRepository);
	}

	@Bean
	public ShipmentFactory shipmentFactory() {
		return new ShipmentFactory();
	}

	@Bean
	public ShipmentCreationService shipmentCreationService(final ShipmentRepository shipmentRepository,
														   final ShipmentFactory shipmentFactory,
														   final TrackingNumberGenerationService trackingNumberGenerationService,
														   final ShipmentPricingServicePort shipmentPricingServicePort,
														   final DomainEventPublisher domainEventPublisher) {
		return new ShipmentCreationService(shipmentRepository, shipmentFactory, trackingNumberGenerationService,
				shipmentPricingServicePort, domainEventPublisher,
				LOGGER_FACTORY.getLogger(ShipmentCreationService.class));
	}

	@Bean
	public ShipmentAddressChangeService shipmentAddressChangeService(final ShipmentRepository shipmentRepository,
																	 final DomainEventPublisher domainEventPublisher) {
		return new ShipmentAddressChangeService(shipmentRepository, domainEventPublisher);
	}

	@Bean
	public ShipmentPort shipmentPort(final ShipmentRepository shipmentRepository,
									 final DepartmentCountryAvailabilityService departmentCountryAvailabilityService,
									 final ShipmentResultFactory shipmentResultFactory,
									 final TrackingNumberGenerationService trackingNumberGenerationService,
                                     final ShipmentConfigurationPort shipmentConfigurationServicePort,
                                     final ShipmentDeliveryStrategyResolver shipmentDeliveryStrategyResolver,
                                     final ShipmentStatusChangeStrategyResolver shipmentStatusChangeStrategyResolver,
                                     final DomainEventPublisher domainEventPublisher,
                                     final ShipmentDepartmentResolutionService shipmentDepartmentResolutionService,
                                     final PostalCodeServicePort postalCodeServicePort,
                                     final OperatorServicePort shipmentOperatorServicePort,
                                     final ShipmentCreationService shipmentCreationService,
                                     final ShipmentAddressChangeService shipmentAddressChangeService,
                                     final ShipmentFactory shipmentFactory) {
		final AddressValidationService addressValidationService = new AddressValidationService();
		final ShipmentFeatureValidationService shipmentFeatureValidationService = new ShipmentFeatureValidationService();
		final ShipmentCountryService shipmentCountryService =
				new ShipmentCountryService(postalCodeServicePort, departmentCountryAvailabilityService);
		final Logger shipmentPortLogger = LOGGER_FACTORY.getLogger(ShipmentPortImpl.class);
		return new ShipmentPortImpl(shipmentRepository,
				shipmentPortLogger,
				shipmentResultFactory,
				trackingNumberGenerationService,
				shipmentConfigurationServicePort,
                shipmentDeliveryStrategyResolver, shipmentStatusChangeStrategyResolver,
                domainEventPublisher, shipmentDepartmentResolutionService, addressValidationService,
                shipmentCountryService, shipmentOperatorServicePort,
                new ShipmentCreationValidationService(shipmentCountryService, addressValidationService,
                        shipmentFeatureValidationService, new ShipmentStateValidatorServiceImpl(),
                        postalCodeServicePort),
                shipmentCreationService,
                shipmentAddressChangeService,
                new ShipmentPaymentService(shipmentRepository, domainEventPublisher, shipmentPortLogger),
                shipmentFactory, shipmentFeatureValidationService);
	}

    @Bean
    public BillingCustomerServicePort billingCustomerServicePort(
            final BillingCustomerApiService billingCustomerApiService) {
        return new BillingCustomerServiceAdapter(billingCustomerApiService);
    }

    @Bean
    public ShipmentCustomerPort shipmentCustomerPort(final ShipmentActorServicePort shipmentActorServicePort,
                                                     final BillingCustomerServicePort billingCustomerServicePort) {
        return new ShipmentCustomerPortImpl(shipmentActorServicePort, billingCustomerServicePort);
    }

    @Bean
    public ShipmentPricingServicePort shipmentPricingServicePort(final PriceQuoteApiService priceQuoteApiService) {
        return new ShipmentPricingServiceAdapter(priceQuoteApiService, new ShipmentPricingRequestMapper());
    }

    @Bean
    public OperatorServicePort shipmentOperatorServicePort(final OperatorApiService operatorApiService) {
        return new OperatorServiceAdapter(operatorApiService);
    }

    @Bean
    public ShipmentDepartmentResolutionService shipmentDepartmentResolutionService(
            final PickupPointServicePort pickupPointServicePort,
            final OperatorContextProvider operatorContextProvider,
            final DestinationDepartmentResolver shipmentDestinationDepartmentResolver,
            final ShipmentReadModelRepository shipmentReadModelRepository,
            final DepartmentServicePort departmentServicePort) {
        return new ShipmentDepartmentResolutionService(pickupPointServicePort, operatorContextProvider,
                shipmentDestinationDepartmentResolver, shipmentReadModelRepository, departmentServicePort);
    }

    @Bean
    public DestinationDepartmentResolverPort shipmentDestinationDepartmentResolverPort(
            final GeocodingCoordinatesService geocodingCoordinatesService,
            final DeliveryAreaApiService deliveryAreaApiService,
            final VoronoiService voronoiService,
            final DepartmentApiService departmentApiService,
            final OperatorConfigurationApiService operatorConfigurationApiService) {
        return new DestinationDepartmentResolverAdapter(geocodingCoordinatesService, deliveryAreaApiService,
                voronoiService, departmentApiService, operatorConfigurationApiService,
                new DestinationDepartmentRequestMapper());
    }

    @Bean
    public DepartmentCapacityServicePort shipmentDepartmentCapacityServicePort(
            final DepartmentCapacityApiService departmentCapacityApiService) {
        return new DepartmentCapacityServiceAdapter(departmentCapacityApiService);
    }

    @Bean
    public DestinationCapacityAllocator shipmentDestinationCapacityAllocator(
            final ShipmentReadModelRepository shipmentReadModelRepository,
            final DepartmentCapacityServicePort shipmentDepartmentCapacityServicePort) {
        return new DestinationCapacityAllocator(shipmentReadModelRepository, shipmentDepartmentCapacityServicePort,
                Clock.systemDefaultZone());
    }

    @Bean
    public DestinationDepartmentResolver shipmentDestinationDepartmentResolver(
            final DestinationDepartmentResolverPort shipmentDestinationDepartmentResolverPort,
            final DestinationCapacityAllocator shipmentDestinationCapacityAllocator) {
        return new DestinationDepartmentResolver(shipmentDestinationDepartmentResolverPort,
                shipmentDestinationCapacityAllocator);
    }

    @Bean
    public PickupPointServicePort pickupPointServicePort(final PickupPointApiService pickupPointApiService) {
        return new PickupPointServiceAdapter(pickupPointApiService);
    }

    @Bean
    public ShipmentDeliveryStrategy shipmentDeliveredStrategy() {
        return new ShipmentDeliveredStrategy();
    }

    @Bean
    public ShipmentDeliveryStrategy shipmentReturnedStrategy() {
        return new ShipmentReturnedStrategy();
    }

    @Bean
    public ShipmentDeliveryStrategy shipmentRedirectedStrategy() {
        return new ShipmentRedirectedStrategy();
    }

    @Bean
    public ShipmentDeliveryStrategy shipmentSentStrategy() {
        return new ShipmentSentStrategy();
    }

    @Bean
    public ShipmentDeliveryStrategy shipmentUnchangedStrategy() {
        return new ShipmentUnchangedStrategy();
    }

    @Bean
    public ShipmentDeliveryStrategyResolver shipmentDeliveryStrategyResolver(
            final List<ShipmentDeliveryStrategy> strategies) {
        return new ShipmentDeliveryStrategyResolver(strategies);
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentCreatedStatusChangeStrategy() {
        return new ShipmentCreatedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentPlannedStatusChangeStrategy() {
        return new ShipmentPlannedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentCollectedStatusChangeStrategy() {
        return new ShipmentCollectedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentAcceptedStatusChangeStrategy() {
        return new ShipmentAcceptedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentRedirectedStatusChangeStrategy() {
        return new ShipmentRedirectedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentReroutedStatusChangeStrategy() {
        return new ShipmentReroutedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentSentStatusChangeStrategy() {
        return new ShipmentSentStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentHandedOverStatusChangeStrategy() {
        return new ShipmentHandedOverStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentSentOutForDeliveryStatusChangeStrategy() {
        return new ShipmentSentOutForDeliveryStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentDeliveredStatusChangeStrategy() {
        return new ShipmentDeliveredStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentUndeliverableStatusChangeStrategy() {
        return new ShipmentUndeliverableStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentLostStatusChangeStrategy() {
        return new ShipmentLostStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentReturnedStatusChangeStrategy() {
        return new ShipmentReturnedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentPreparedStatusChangeStrategy() {
        return new ShipmentPreparedStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategy shipmentCanceledStatusChangeStrategy() {
        return new ShipmentCanceledStatusChangeStrategy();
    }

    @Bean
    public ShipmentStatusChangeStrategyResolver shipmentStatusChangeStrategyResolver(
            final List<ShipmentStatusChangeStrategy> strategies) {
        return new ShipmentStatusChangeStrategyResolver(strategies);
    }

	@Bean
	public ShipmentConfigurationPort shipmentConfigurationServicePort(
			final OperatorConfigurationApiService operatorConfigurationApiService,
			final OperatorShipmentConfigurationMapper operatorShipmentConfigurationMapper,
            final CurrentDepartmentCodePort currentDepartmentCodePort) {
		return new ShipmentConfigurationServiceAdapter(
                operatorConfigurationApiService,
                operatorShipmentConfigurationMapper,
                currentDepartmentCodePort);
	}

    @Bean
    public CurrentDepartmentCodePort currentDepartmentCodePort(
            final OperatorContextProvider operatorContextProvider,
            final DepartmentServicePort departmentServicePort) {
        return new OperatorContextDepartmentCodeAdapter(operatorContextProvider, departmentServicePort);
    }

	@Bean
	public OperatorShipmentConfigurationMapper operatorShipmentConfigurationMapper() {
		return new OperatorShipmentConfigurationMapper();
	}

	@Bean
	public ShipmentApiService shipmentApiService(final ShipmentPort shipmentPort,
                                                final ShipmentApiServiceMapper shipmentApiServiceMapper,
                                                final OperatorContext operatorContext) {
		return new ShipmentApiServiceAdapter(shipmentPort, shipmentApiServiceMapper, operatorContext);
	}

	@Bean
	public ShipmentLogisticsApiService shipmentLogisticsApiService(final ShipmentPort shipmentPort,
                                                                  final ShipmentApiServiceMapper shipmentApiServiceMapper) {
		return new ShipmentLogisticsApiServiceAdapter(shipmentPort, shipmentApiServiceMapper);
	}

    @Bean
    public ShipmentStatisticsRepository shipmentStatisticsRepository(
            final OperatorFilteredRepository<ShipmentReadEntity> repository) {
        return new ShipmentStatisticsRepositoryImpl(repository);
    }

    @Bean
    public ShipmentStatisticsPort shipmentStatisticsPort(final ShipmentStatisticsRepository shipmentStatisticsRepository) {
        return new ShipmentStatisticsPortImpl(shipmentStatisticsRepository);
    }

    @Bean
    public ShipmentStatisticsApiService shipmentStatisticsApiService(final ShipmentStatisticsPort shipmentStatisticsPort) {
        return new ShipmentStatisticsApiServiceAdapter(shipmentStatisticsPort, new ShipmentStatisticsApiMapper());
    }

    @Bean
    public ShipmentManagementApiService shipmentManagementApiService(
            final ShipmentPort shipmentPort,
            final ShipmentRequestValidator shipmentRequestValidator,
            final ShipmentRequestMapper shipmentRequestMapper) {
        return new ShipmentManagementApiServiceAdapter(shipmentPort, shipmentRequestValidator, shipmentRequestMapper);
    }

    @Bean
    public ShipmentApiServiceMapper shipmentApiServiceMapper() {
        return new ShipmentApiServiceMapper();
    }

	@Bean
	public TrackingSequenceRepository trackingSequenceRepository(final TrackingSequenceReadRepository repository) {
		return new TrackingSequenceRepositoryImpl(repository);
	}

	@Bean
	public TrackingNumberService trackingNumberService() {
		return new TrackingNumberServiceImpl();
	}

	@Bean
	public TrackingNumberSequenceService trackingNumberSequenceService(
			final TrackingSequenceRepository trackingSequenceRepository) {
		return new TrackingNumberSequenceService(trackingSequenceRepository);
	}

	@Bean
	public TrackingNumberGenerationService trackingNumberGenerationService(
			final TrackingNumberService trackingNumberService,
			final TrackingNumberSequenceService trackingNumberSequenceService,
			final DepartmentServicePort departmentServicePort) {
		return new TrackingNumberGenerationService(trackingNumberService, trackingNumberSequenceService,
				departmentServicePort);
	}
	
	@Bean
	public MailNotificationServicePort mailNotificationServicePort(
			final NotificationEventPublisher notificationEventPublisher) {
		return new MailNotificationServiceAdapter(notificationEventPublisher);
	}
	
	@Bean
	public CountryRepository countryRepository(final CountryReadRepository repository) {
		return new CountryRepositoryImpl(repository);
	}

	@Bean
	@ConditionalOnProperty(name = "services.mock", havingValue = "true", matchIfMissing = true)
	public RouteLogServicePort routeLogServiceMockPort() {
		LOGGER_FACTORY.getLogger(ShipmentConfiguration.class).warn("Using mock Route log service port");
		return new RouteLogServiceMockAdapter();
	}

	@Bean(name = "shipment.routeLogServicePort")
	@ConditionalOnProperty(name = "services.mock", havingValue = "false")
	public RouteLogServicePort routeLogServicePort(final GenericFeignResourceService genericFeignResourceService,
											   final RouteTrackerLogProperties routeTrackerLogProperties,
											   final RouteLogRecordMapper routeLogRecordMapper) {
		LOGGER_FACTORY.getLogger(ShipmentConfiguration.class).warn("Using Route log service port");
		return new RouteLogServiceClient(genericFeignResourceService, routeTrackerLogProperties,
				routeLogRecordMapper);
	}

	@Bean
	public FeignHttpMessageConverters feignHttpMessageConverters(
			final ObjectProvider<ClientHttpMessageConvertersCustomizer> clientHttpMessageConvertersCustomizers,
			final ObjectProvider<HttpMessageConverterCustomizer> httpMessageConverterCustomizers) {
		return new FeignHttpMessageConverters(clientHttpMessageConvertersCustomizers, httpMessageConverterCustomizers);
	}

	@Bean
	public GenericFeignClientFactory genericFeignClientFactory(final ObjectProvider<FeignHttpMessageConverters> messageConverters,
															  final CurrentUserApiService currentUserApiService) {
		return new GenericFeignClientFactory(messageConverters, currentUserApiService);
	}

	@Bean
	public GenericFeignResourceService genericFeignResourceService(final GenericFeignClientFactory genericFeignClientFactory,
																  final ObjectMapper objectMapper) {
		return new GenericFeignResourceService(genericFeignClientFactory, objectMapper);
	}

	@Bean
	public DepartmentServicePort shipmentDepartmentServicePort(final DepartmentApiService departmentApiService) {
		return new DepartmentServiceAdapter(departmentApiService);
	}

	@Bean
	public UserServicePort shipmentUserServicePort(final UserApiService userApiService) {
		return new UserServiceClient(userApiService);
	}

	@Bean
	public RouteLogService routeLogService(final RouteLogServicePort routeLogServicePort,
										 final DepartmentServicePort departmentServicePort,
										 final UserServicePort userServicePort) {
		return new RouteLogServiceImpl(routeLogServicePort, departmentServicePort, userServicePort);
	}

	@Bean
	public RouteLogRecordMapper routeLogRecordMapper() {
		return new RouteLogRecordMapper();
	}

	@Bean
	public ShipmentRepository shipmentRepository(final OperatorFilteredRepository<ShipmentEntity> repository,
                                                 final NoOperatorContextRepository<ShipmentEntity> noOperatorContextRepository,
                                                 final ShipmentPersistenceMapper persistenceMapper) {
		LOGGER_FACTORY.getLogger(ShipmentConfiguration.class).warn("Using Shipment repository");
		return new ShipmentRepositoryImpl(repository, noOperatorContextRepository, persistenceMapper);
	}

	@Bean
	public ShipmentReadModelRepository shipmentReadModelRepository(
			final OperatorFilteredRepository<ShipmentReadEntity> repository,
            final ShipmentPersistenceMapper persistenceMapper) {
		LOGGER_FACTORY.getLogger(ShipmentConfiguration.class).warn("Using Shipment read model repository");
		return new ShipmentReadModelRepositoryImpl(repository, persistenceMapper);
	}

	@Bean
	public ShipmentReadModelSyncPort shipmentReadModelSyncPort(
			final ShipmentReadModelRepository shipmentReadModelRepository,
			final ShipmentRepository shipmentRepository) {
		return new ShipmentReadModelSyncServiceImpl(shipmentReadModelRepository, shipmentRepository);
	}

	@Bean
	public ShipmentRequestMapper shipmentRequestMapper() {
		return Mappers.getMapper(ShipmentRequestMapper.class);
	}

	@Bean
	public ShipmentResponseMapper shipmentResponseMapper() {
		return Mappers.getMapper(ShipmentResponseMapper.class);
	}

	@Bean
	public ShipmentRequestValidator shipmentRequestValidator() {
		return new ShipmentRequestValidatorImpl();
	}

	@Bean
	public SpecificationRepository<ShipmentSearchCriteria, ShipmentListEntry> specificationShipmentRepository(
			final OperatorFilteredRepository<ShipmentReadEntity> repository,
            final ShipmentPersistenceMapper persistenceMapper) {
		return new SpecificationShipmentRepositoryImpl(repository, persistenceMapper);
	}

    @Bean
    public ShipmentPersistenceMapper shipmentPersistenceMapper() {
        return new ShipmentPersistenceMapper();
    }

	@Bean("shipment.routeTrackerLogProperties")
	public RouteTrackerLogProperties routeTrackerLogProperties() {
		return new RouteTrackerLogProperties();
	}

    @Bean
    public ShipmentQueryPort shipmentQueryPort(
            final SpecificationRepository<ShipmentSearchCriteria, ShipmentListEntry> specificationShipmentRepository,
            final ShipmentResultFactory shipmentResultFactory) {
        return new ShipmentQueryPortImpl(specificationShipmentRepository, shipmentResultFactory);
    }

}
