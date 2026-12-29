package com.warehouse.shipment;

import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.shipment.domain.event.ShipmentDelivered;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.enumeration.*;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.exceptionhandler.exception.RestException;
import com.warehouse.returning.api.dto.LongValueDto;
import com.warehouse.returning.api.dto.ReturnDetailsDto;
import com.warehouse.returning.api.dto.StringValueDto;
import com.warehouse.shipment.domain.service.ShipmentFeatureValidationService;
import com.warehouse.shipment.application.port.primary.ShipmentPortImpl;
import com.warehouse.shipment.application.port.primary.command.ChangeShipmentTypeRequest;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.primary.command.ShipmentHandoverCommand;
import com.warehouse.shipment.application.port.primary.command.ShipmentStatusRequest;
import com.warehouse.shipment.application.port.primary.result.ShipmentRouteLog;
import com.warehouse.shipment.application.port.primary.result.ShipmentCreateResponse;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentReturnRequestResult;
import com.warehouse.shipment.application.port.secondary.*;
import com.warehouse.shipment.application.service.*;
import com.warehouse.shipment.application.service.delivery.ShipmentDeliveryStrategyResolver;
import com.warehouse.shipment.application.service.status.*;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.commonassets.enumeration.CancellationReason;
import com.warehouse.shipment.domain.vo.PricedShipment;
import com.warehouse.shipment.domain.enumeration.PackagingType;
import com.warehouse.shipment.domain.enumeration.PersonType;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.event.*;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFactory;
import com.warehouse.shipment.application.port.primary.result.ShipmentRejectionResult;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.domain.service.AddressValidationService;
import com.warehouse.shipment.domain.service.ShipmentStateValidatorServiceImpl;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.CustomerReference;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.LengthUnit;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.WeightUnit;
import com.warehouse.shipment.domain.vo.conf.TenantShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentLimits;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.ShipmentValidationRules;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberDateFormat;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberPrefixMode;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberRule;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberSource;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.infrastructure.adapter.secondary.exception.ShipmentNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.warehouse.shipment.DataTestCreator.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentPortImplTest {

    private static final HandoverReceipt NEIGHBOUR_RECEIPT =
            new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5");

    private static final HandoverReceipt RECIPIENT_RECEIPT =
            new HandoverReceipt(HandoverPlace.RECIPIENT, "Anna Odbiorca", null);

    @Mock
    private RouteLogService routeLogService;

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private ReturningServicePort returningServicePort;

    @Mock
    private TenantServicePort tenantServicePort;


    @Mock
    private TenantContextProvider tenantContextProvider;

    @Mock
    private ShipmentDeliveryStrategyResolver shipmentDeliveryStrategyResolver;

    @Mock
    private TrackingNumberGenerationService trackingNumberGenerationService;

    @Mock
    private ShipmentConfigurationPort shipmentConfigurationPort;

    @Mock
    private DepartmentCountryAvailabilityService departmentCountryAvailabilityService;

    @Mock
    private Logger logger;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private DepartmentServicePort departmentServicePort;

    @Mock
    private PickupPointServicePort pickupPointServicePort;

    @Mock
    private DestinationDepartmentResolver destinationDepartmentResolver;

    @Mock
    private ShipmentReadModelRepository shipmentReadModelRepository;

    @Mock
    private PostalCodeServicePort postalCodeServicePort;

    @Mock
    private ShipmentPricingServicePort shipmentPricingServicePort;

    private static final PricedShipment PRICED_SHIPMENT = new PricedShipment(new PriceQuoteId(55L),
            new com.warehouse.commonassets.model.Money(new java.math.BigDecimal("24.60"), Currency.PLN));

    private final AddressValidationService addressValidationService = new AddressValidationService();

    private ShipmentPortImpl shipmentPort;

    private static final String SHIPMENT_WAS_NOT_FOUND = "Shipment not found";

    @BeforeEach
    void setUp() {
		final ShipmentStatusChangeStrategyResolver shipmentStatusChangeStrategyResolver =
				new ShipmentStatusChangeStrategyResolver(List.of(
						new ShipmentPlannedStatusChangeStrategy(),
						new ShipmentCreatedStatusChangeStrategy(),
						new ShipmentAcceptedStatusChangeStrategy(),
						new ShipmentRedirectedStatusChangeStrategy(),
						new ShipmentReroutedStatusChangeStrategy(),
						new ShipmentSentStatusChangeStrategy(),
						new ShipmentHandedOverStatusChangeStrategy(),
						new ShipmentDeliveredStatusChangeStrategy(),
						new ShipmentReturnedStatusChangeStrategy(),
						new ShipmentPreparedStatusChangeStrategy(),
						new ShipmentCanceledStatusChangeStrategy(),
						new ShipmentLostStatusChangeStrategy()));
		final ShipmentResultFactory shipmentResultFactory = new ShipmentResultFactory(
				departmentServicePort, routeLogService, returningServicePort, mock(ShipmentReadModelRepository.class));
		final ShipmentDepartmentResolutionService shipmentDepartmentResolutionService =
				new ShipmentDepartmentResolutionService(pickupPointServicePort, tenantContextProvider,
						destinationDepartmentResolver, shipmentReadModelRepository, departmentServicePort);
		final ShipmentCountryService shipmentCountryService =
				new ShipmentCountryService(this.postalCodeServicePort, this.departmentCountryAvailabilityService);
		final ShipmentFeatureValidationService shipmentFeatureValidationService = new ShipmentFeatureValidationService();
		shipmentPort = new ShipmentPortImpl(shipmentRepository,
				this.logger,
				shipmentResultFactory,
                this.trackingNumberGenerationService, this.shipmentConfigurationPort,
                shipmentDeliveryStrategyResolver, shipmentStatusChangeStrategyResolver,
                this.domainEventPublisher, shipmentDepartmentResolutionService, addressValidationService,
                shipmentCountryService, tenantServicePort,
                new ShipmentCreationValidationService(shipmentCountryService, this.addressValidationService,
                        shipmentFeatureValidationService, new ShipmentStateValidatorServiceImpl(),
                        this.postalCodeServicePort),
                new ShipmentCreationService(shipmentRepository, new ShipmentFactory(),
                        this.trackingNumberGenerationService, this.shipmentPricingServicePort,
                        this.domainEventPublisher, this.logger),
                new ShipmentAddressChangeService(shipmentRepository, this.domainEventPublisher),
                new ShipmentPaymentService(shipmentRepository, this.domainEventPublisher, this.logger),
                new ShipmentFactory(), shipmentFeatureValidationService);
        lenient().when(this.shipmentPricingServicePort.quote(any(ShipmentCreateCommand.class),
                        any(ShipmentServiceLevel.class)))
                .thenReturn(Result.success(PRICED_SHIPMENT));
        lenient().when(this.postalCodeServicePort.findCountryCode("00-000", "test"))
                .thenReturn(Optional.of(CountryCode.PL), Optional.of(CountryCode.DE));
        lenient().when(this.postalCodeServicePort.cityMatches("00-000", "test")).thenReturn(true);
        lenient().when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(null));
	}

    @Test
    void shouldShip() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        request.setServiceLevel(ShipmentServiceLevel.EXPRESS);
        request.setPackagingType(PackagingType.BOX);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-100");
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(trackingNumber);
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);

        final Result<ShipmentCreateResponse, ErrorCode> response = shipmentPort.ship(request);

        assertTrue(response.isSuccess());
        assertEquals(trackingNumber.value(), response.getSuccess().trackingNumber());
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        final ShipmentDeliveryPlan deliveryPlan = publishedDeliveryPlan();
        assertNull(deliveryPlan.destinationDepartmentId());
        assertEquals(new DepartmentId(9L), deliveryPlan.originDepartmentId());
        assertEquals(PickupMethod.DEPARTMENT, deliveryPlan.pickupMethod());
        assertEquals(DeliveryMethod.COURIER, deliveryPlan.deliveryMethod());
        assertEquals(CountryCode.PL, shipmentCaptor.getValue().getSender().getAddress().getCountryCode());
        assertEquals(CountryCode.DE, shipmentCaptor.getValue().getRecipient().getAddress().getCountryCode());
        assertEquals(ShipmentServiceLevel.EXPRESS, shipmentCaptor.getValue().getServiceLevel());
        assertEquals(PackagingType.BOX, shipmentCaptor.getValue().getPackagingType());
        assertEquals(shipmentCaptor.getValue().getCreatedAt(), shipmentCaptor.getValue().getUpdatedAt());
        assertEquals(PaymentState.UNPAID, shipmentCaptor.getValue().getPaymentState());
        assertEquals(PRICED_SHIPMENT.quoteId(), shipmentCaptor.getValue().getPriceQuoteId());
        assertEquals(PRICED_SHIPMENT.gross(), shipmentCaptor.getValue().getPrice());
        verify(this.shipmentPricingServicePort).quote(request, ShipmentServiceLevel.EXPRESS);
        verifyNoInteractions(pickupPointServicePort);
    }

    @Test
    void shouldResolveDestinationDepartmentOfCourierShipmentAndUseItForTrackingNumber() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        final DepartmentId destinationDepartmentId = new DepartmentId(8L);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(destinationDepartmentId));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), eq(destinationDepartmentId)))
                .thenReturn(new TrackingNumber("WR1-100"));

        final Result<ShipmentCreateResponse, ErrorCode> response = shipmentPort.ship(request);

        assertEquals("WR1-100", response.getSuccess().trackingNumber());
        assertEquals(destinationDepartmentId, publishedDeliveryPlan().destinationDepartmentId());
    }

    @Test
    void shouldCreateShipmentWithoutPricingWhenPaymentsDisabled() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        final TenantShipmentConfiguration configuration = paymentsDisabledConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-101"));
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);

        final Result<ShipmentCreateResponse, ErrorCode> response = shipmentPort.ship(request);

        assertTrue(response.isSuccess());
        assertFalse(response.getSuccess().paymentRequired());
        verifyNoInteractions(this.shipmentPricingServicePort);
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        assertEquals(PaymentState.NOT_REQUIRED, shipmentCaptor.getValue().getPaymentState());
        assertNull(shipmentCaptor.getValue().getPrice());
        assertNull(shipmentCaptor.getValue().getPriceQuoteId());
    }

    @Test
    void shouldPriceShipmentWhenPaymentsEnabled() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-102"));
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);
        request.setBillingCustomerId(new BillingCustomerId(55L));

        final Result<ShipmentCreateResponse, ErrorCode> response = shipmentPort.ship(request);

        assertTrue(response.getSuccess().paymentRequired());
        verify(this.shipmentPricingServicePort).quote(any(ShipmentCreateCommand.class),
                any(ShipmentServiceLevel.class));
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        assertEquals(new BillingCustomerId(55L), shipmentCaptor.getValue().getBillingCustomerId());
        assertEquals(PaymentState.UNPAID, shipmentCaptor.getValue().getPaymentState());
        assertEquals(PRICED_SHIPMENT.gross(), shipmentCaptor.getValue().getPrice());
    }

    @Test
    void shouldAllowCollectionOfShipmentCreatedWithPaymentsDisabled() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        final TenantShipmentConfiguration configuration = paymentsDisabledConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-103"));
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);
        shipmentPort.ship(request);
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        final Shipment created = shipmentCaptor.getValue();

        created.notifyShipmentCollected();

        assertEquals(ShipmentStatus.COLLECTED, created.getShipmentStatus());
    }

    @Test
    void shouldReturnNotPriceableFailureFromShip() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(permissiveConfiguration());
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.shipmentPricingServicePort.quote(request, ShipmentServiceLevel.STANDARD))
                .thenReturn(Result.failure(ErrorCode.SHIPMENT_NOT_PRICEABLE));

        final Result<ShipmentCreateResponse, ErrorCode> result = shipmentPort.ship(request);

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.SHIPMENT_NOT_PRICEABLE, result.getFailure());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
        verifyNoInteractions(trackingNumberGenerationService);
    }

    @Test
    void shouldRejectSplitOfUnpaidShipmentWithoutSavingParent() {
        final Shipment shipment = unpaidShipment();
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.trackingNumberGenerationService.generate(eq(configuration.trackingNumberRule()),
                any(ShipmentId.class), any())).thenReturn(new TrackingNumber("MGR-PARENT"));

        assertThrows(com.warehouse.shipment.domain.exception.ShipmentModificationException.class,
                () -> shipmentPort.changeShipmentTypeTo(new ChangeShipmentTypeRequest(shipmentId(), ShipmentType.CHILD)));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldRejectRedirectStatusOfUnpaidShipment() {
        final Shipment shipment = unpaidShipment();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        assertThrows(com.warehouse.shipment.domain.exception.ShipmentModificationException.class,
                () -> shipmentPort.changeShipmentStatusTo(new ShipmentStatusRequest(shipmentId(), ShipmentStatus.REDIRECT)));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldCreateParentAsPaymentNotRequiredWhenShipmentIsSplit() {
        final Shipment shipment = shipment();
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.trackingNumberGenerationService.generate(eq(configuration.trackingNumberRule()),
                any(ShipmentId.class), any())).thenReturn(new TrackingNumber("MGR-PARENT"));
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);

        shipmentPort.changeShipmentTypeTo(new ChangeShipmentTypeRequest(shipmentId(), ShipmentType.CHILD));

        verify(this.shipmentRepository, times(2)).createOrUpdate(shipmentCaptor.capture());
        final Shipment parent = shipmentCaptor.getAllValues().stream()
                .filter(saved -> !shipmentId().equals(saved.getShipmentId()))
                .findFirst()
                .orElseThrow();
        assertEquals(PaymentState.NOT_REQUIRED, parent.getPaymentState());
        assertNull(parent.getPriceQuoteId());
        assertEquals(shipmentId(), parent.getShipmentRelatedId());
        final ShipmentDerivation derivation = publishedEvent(ShipmentCreated.class).getDerivation().orElseThrow();
        assertEquals(shipmentId(), derivation.sourceShipmentId());
        assertEquals(ShipmentDerivationType.SPLIT, derivation.type());
    }

    @Test
    void shouldShipExternalWithTemporaryTrackingNumberAndUnknownOrigin() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        request.setSource(ShipmentSource.EXTERNAL);
        final TenantShipmentConfiguration defaults = permissiveConfiguration();
        final TenantShipmentConfiguration configuration = new TenantShipmentConfiguration(
                defaults.validationRules(), defaults.labelSettings(), defaults.limits(), defaults.workflowSettings(),
                new TrackingNumberRule(TrackingNumberPrefixMode.DEPARTMENT_CODE, null, "-",
                        TrackingNumberSource.SEQUENCE, 8, true, TrackingNumberDateFormat.YYYYMMDD, true),
                defaults.notificationSettings(), defaults.paymentsEnabled(), defaults.features());
        final TrackingNumber temporary = new TrackingNumber("tmp-1");
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.trackingNumberGenerationService.temporary()).thenReturn(temporary);

        final Result<ShipmentCreateResponse, ErrorCode> response = shipmentPort.ship(request);

        assertTrue(response.isSuccess());
        assertEquals(temporary.value(), response.getSuccess().trackingNumber());
        assertNull(publishedDeliveryPlan().originDepartmentId());
        verify(this.trackingNumberGenerationService, never()).generate(any(ShipmentWorkflowSettings.class),
                any(TrackingNumberRule.class), any(ShipmentId.class));
        verify(this.trackingNumberGenerationService, never()).generate(any(TrackingNumberRule.class),
                any(ShipmentId.class), any(DepartmentId.class));
        verify(this.trackingNumberGenerationService, never()).generate(any(), any(), any(), any());
        verify(this.tenantContextProvider, never()).currentDepartmentId();
    }

    @ParameterizedTest
    @EnumSource(value = PickupMethod.class, names = {"LOCKER", "PICKUP_POINT"})
    void shouldCreatePlannedPickupPointShipmentWithDeliveryDepartment(
            final PickupMethod pickupMethod) {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        request.setPickupMethod(pickupMethod);
        final PickupPointId pickupPointId = new PickupPointId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        request.setPickupPointId(pickupPointId);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.pickupPointServicePort.findDepartmentId(pickupPointId))
                .thenReturn(Optional.of(new DepartmentId(11L)));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-PLANNED"));
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);

        final Result<ShipmentCreateResponse, ErrorCode> result = shipmentPort.ship(request);

        assertTrue(result.isSuccess());
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        assertEquals(ShipmentStatus.PLANNED, shipmentCaptor.getValue().getShipmentStatus());
        final ShipmentDeliveryPlan deliveryPlan = publishedDeliveryPlan();
        assertEquals(pickupMethod, deliveryPlan.pickupMethod());
        assertEquals(DeliveryMethod.COURIER, deliveryPlan.deliveryMethod());
        assertNull(deliveryPlan.destinationDepartmentId());
        assertEquals(new DepartmentId(11L), deliveryPlan.originDepartmentId());
        assertEquals(pickupPointId, deliveryPlan.pickupPointId());
        verify(this.tenantContextProvider, never()).currentDepartmentId();
        assertEquals(configuration.workflowSettings().defaultServiceLevel(), shipmentCaptor.getValue().getServiceLevel());
        assertNull(shipmentCaptor.getValue().getPackagingType());
    }

    @Test
    void shouldRejectPickupPointWithoutOriginDepartment() {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        request.setPickupMethod(PickupMethod.PICKUP_POINT);
        final PickupPointId pickupPointId = PickupPointId.generate();
        request.setPickupPointId(pickupPointId);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.pickupPointServicePort.findDepartmentId(pickupPointId)).thenReturn(Optional.empty());

        final Result<ShipmentCreateResponse, ErrorCode> result = shipmentPort.ship(request);

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE, result.getFailure());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
        verify(this.tenantContextProvider, never()).currentDepartmentId();
    }

    @ParameterizedTest
    @EnumSource(value = DeliveryMethod.class, names = {"LOCKER", "PICKUP_POINT"})
    void shouldUseDeliveryPickupPointDepartmentAsDestination(final DeliveryMethod deliveryMethod) {
        final ShipmentCreateCommand request = shipmentCreateCommand();
        request.setDeliveryMethod(deliveryMethod);
        final PickupPointId deliveryPickupPointId = PickupPointId.generate();
        request.setDeliveryPickupPointId(deliveryPickupPointId);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.pickupPointServicePort.findDepartmentId(deliveryPickupPointId))
                .thenReturn(Optional.of(new DepartmentId(12L)));
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-DELIVERY-POINT"));
        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);

        final Result<ShipmentCreateResponse, ErrorCode> result = shipmentPort.ship(request);

        assertTrue(result.isSuccess());
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        final ShipmentDeliveryPlan deliveryPlan = publishedDeliveryPlan();
        assertEquals(new DepartmentId(12L), deliveryPlan.destinationDepartmentId());
        assertEquals(deliveryPickupPointId, deliveryPlan.deliveryPickupPointId());
        verifyNoInteractions(this.departmentServicePort);
    }

    @Test
    void shouldChangeShipmentStatusToRedirected() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.REDIRECT);
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);
        shipmentPort.changeShipmentStatusTo(request);
        assertEquals(ShipmentStatus.REDIRECT, shipment.getShipmentStatus());
        assertEquals(ShipmentType.CHILD, shipment.getShipmentType());
        assertNotNull(shipment.getShipmentRelatedId());
        assertTrue(shipment.getLocked());
        verify(shipmentRepository).createOrUpdate(shipment);
    }

    @Test
    void shouldRejectAcceptingPlannedShipmentBeforeItIsSent() {
        final Shipment shipment = plannedShipment();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        assertThrows(com.warehouse.shipment.domain.exception.ShipmentModificationException.class,
                () -> shipmentPort.changeShipmentStatusTo(new ShipmentStatusRequest(shipmentId(), ShipmentStatus.ACCEPTED)));

        assertEquals(ShipmentStatus.PLANNED, shipment.getShipmentStatus());
        verify(shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldChangeShipmentStatusToRerouted() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.REROUTE);
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);
        shipmentPort.changeShipmentStatusTo(request);
        assertEquals(ShipmentStatus.REROUTE, shipment.getShipmentStatus());
        verify(shipmentRepository).createOrUpdate(shipment);
    }

    @Test
    void shouldMarkShipmentDeliveredAfterDeliveryCompletion() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);
        shipmentPort.markDelivered(shipmentId);
        assertEquals(ShipmentStatus.DELIVERY, shipment.getShipmentStatus());
        verify(shipmentRepository).createOrUpdate(shipment);
        verify(domainEventPublisher).publish(any());
    }

    @Test
    void shouldPublishHandoverReceiptWhenShipmentIsMarkedDeliveredAfterHandover() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);

        shipmentPort.markDelivered(shipmentId, NEIGHBOUR_RECEIPT);

        assertEquals(ShipmentStatus.DELIVERY, shipment.getShipmentStatus());
        final ShipmentDelivered event = publishedEvent(ShipmentDelivered.class);
        assertEquals(NEIGHBOUR_RECEIPT, event.getHandoverReceipt());
        assertEquals(ShipmentStatus.DELIVERY, event.getSnapshot().shipmentStatus());
        final InOrder inOrder = inOrder(this.shipmentRepository, this.domainEventPublisher);
        inOrder.verify(this.shipmentRepository).createOrUpdate(shipment);
        inOrder.verify(this.domainEventPublisher).publish(event);
    }

    @Test
    void shouldNotMarkAlreadyDeliveredShipmentAgainWithHandoverReceipt() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        shipment.markAsDelivered();
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);

        shipmentPort.markDelivered(shipmentId, NEIGHBOUR_RECEIPT);

        verify(shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldNotMarkAlreadyDeliveredShipmentAgain() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        shipment.markAsDelivered();
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);
        shipmentPort.markDelivered(shipmentId);
        verify(shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldChangeShipmentStatusToSent() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.SENT);
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);
        shipmentPort.changeShipmentStatusTo(request);
        assertEquals(ShipmentStatus.SENT, shipment.getShipmentStatus());
        verify(shipmentRepository).createOrUpdate(shipment);
    }

    @Test
    void shouldRejectManualReturnStatusWithoutRtmProcessing() {
        final Shipment shipment = shipment();
        shipment.markAsDelivered();
        when(shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        assertThrows(IllegalStateException.class,
                () -> shipmentPort.changeShipmentStatusTo(new ShipmentStatusRequest(shipmentId(), ShipmentStatus.RETURN)));

        assertEquals(ShipmentStatus.DELIVERY, shipment.getShipmentStatus());
        verify(shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldChangeShipmentStatusToDelivered() {
        final ShipmentId shipmentId = shipmentId();
        final Shipment shipment = shipment();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.DELIVERY);
        doReturn(shipment)
                .when(shipmentRepository)
                .findById(shipmentId);
        shipmentPort.changeShipmentStatusTo(request);
        assertEquals(ShipmentStatus.DELIVERY, shipment.getShipmentStatus());
        assertTrue(shipment.getLocked());
        verify(shipmentRepository).createOrUpdate(shipment);
    }

    @Test
    void shouldTryChangeShipmentStatusToCreatedAndThrowException() {
        final ShipmentId shipmentId = shipmentId();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.CREATED);
        final Executable executable = () -> shipmentPort.changeShipmentStatusTo(request);
        final RuntimeException exception = assertThrows(RuntimeException.class, executable);
        assertEquals("Shipment already created, status cannot be changed", exception.getMessage());
    }

    @Test
    void shouldNotChangeSenderToWhenShipmentWasNotFound() {
        final ShipmentId shipmentId = shipmentId();
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changePersonTo(sender(), PersonType.SENDER, shipmentId);
        final RestException exception = assertThrows(RestException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeRecipientToWhenShipmentWasNotFound() {
        final ShipmentId shipmentId = shipmentId();
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changePersonTo(recipient(), PersonType.RECIPIENT, shipmentId);
        final RestException exception = assertThrows(RestException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeShipmentTypeToWhenShipmentWasNotFound() {
        final ShipmentId shipmentId = shipmentId();
        final ChangeShipmentTypeRequest request = new ChangeShipmentTypeRequest(shipmentId, ShipmentType.PARENT);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changeShipmentTypeTo(request);
        final ShipmentNotFoundException exception = assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeShipmentStatusToRedirect() {
        final ShipmentId shipmentId = shipmentId();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.REDIRECT);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changeShipmentStatusTo(request);
        final ShipmentNotFoundException exception = assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeShipmentStatusToRerouted() {
        final ShipmentId shipmentId = shipmentId();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.REROUTE);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changeShipmentStatusTo(request);
        final ShipmentNotFoundException exception = assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeShipmentStatusToSent() {
        final ShipmentId shipmentId = shipmentId();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.SENT);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changeShipmentStatusTo(request);
        final ShipmentNotFoundException exception = assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeShipmentStatusToReturned() {
        final ShipmentId shipmentId = shipmentId();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.RETURN);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changeShipmentStatusTo(request);
        final ShipmentNotFoundException exception = assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldNotChangeShipmentStatusToDelivered() {
        final ShipmentId shipmentId = shipmentId();
        final ShipmentStatusRequest request = new ShipmentStatusRequest(shipmentId, ShipmentStatus.DELIVERY);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.changeShipmentStatusTo(request);
        final ShipmentNotFoundException exception = assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldLoadShipment() {
        final ShipmentId shipmentId = new ShipmentId(1L);
        final Shipment expectedShipment = shipment();
        when(shipmentRepository.findById(shipmentId)).thenReturn(expectedShipment);

        final ShipmentResult shipment = shipmentPort.loadShipment(shipmentId);

        assertEquals(expectedShipment.snapshot(), shipment.snapshot());
    }

    @Test
    void shouldNotLoadShipment() {
        final ShipmentId shipmentId = new ShipmentId(0L);
        doThrow(new ShipmentNotFoundException(SHIPMENT_WAS_NOT_FOUND))
                .when(shipmentRepository)
                .findById(shipmentId);
        final Executable executable = () -> shipmentPort.loadShipment(shipmentId);
        final ShipmentNotFoundException exception =
                assertThrows(ShipmentNotFoundException.class, executable);
        assertEquals(SHIPMENT_WAS_NOT_FOUND, exception.getMessage());
    }

    @Test
    void shouldCheckIfShipmentExists() {
        final ShipmentId shipmentId = new ShipmentId(1L);
        when(shipmentRepository.exists(shipmentId)).thenReturn(true);
        final boolean exists = shipmentPort.existsShipment(shipmentId);
        assertTrue(exists);
    }

    @Test
    void shouldCheckIfShipmentNotExists() {
        final ShipmentId shipmentId = new ShipmentId(1L);
        when(shipmentRepository.exists(shipmentId)).thenReturn(false);
        final boolean exists = shipmentPort.existsShipment(shipmentId);
        assertFalse(exists);
    }

    @Test
    void shouldRejectShipmentWhenSenderPostalCodeIsUnknown() {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(permissiveConfiguration());
        when(this.postalCodeServicePort.findCountryCode("00-000", "test")).thenReturn(Optional.empty());

        final Result<ShipmentCreateResponse, ErrorCode> result = this.shipmentPort.ship(shipmentCreateCommand());

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND, result.getFailure());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRejectShipmentWhenRecipientAddressIsNotFound() {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(permissiveConfiguration());
        when(this.departmentCountryAvailabilityService.isCountryAvailable(any())).thenReturn(true);
        when(this.destinationDepartmentResolver.resolve(any()))
                .thenReturn(Result.failure(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND));

        final Result<ShipmentCreateResponse, ErrorCode> result = this.shipmentPort.ship(shipmentCreateCommand());

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND, result.getFailure());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(this.shipmentPricingServicePort);
    }

    @Test
    void shouldRejectShipmentWithoutCustomerReferenceWhenSenderReferenceIsRequired() {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(senderReferenceConfiguration(true));

        final Result<ShipmentCreateResponse, ErrorCode> result = this.shipmentPort.ship(shipmentCreateCommand());

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.SENDER_REFERENCE_REQUIRED, result.getFailure());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(this.shipmentPricingServicePort);
    }

    @Test
    void shouldShipWithCustomerReferenceWhenSenderReferenceIsRequired() {
        final CustomerReference customerReference = new CustomerReference("ZAM-123");
        final ShipmentCreateCommand command = shipmentCreateCommand();
        command.setCustomerReference(customerReference);

        assertEquals(customerReference, shippedWith(senderReferenceConfiguration(true), command)
                .getCustomerReference());
    }

    @Test
    void shouldShipWithoutCustomerReferenceWhenSenderReferenceIsNotRequired() {
        assertNull(shippedWith(senderReferenceConfiguration(false), shipmentCreateCommand()).getCustomerReference());
    }

    @Test
    void shouldRejectShipmentWhenOriginCountryIsUnavailable() {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(permissiveConfiguration());

        final Result<ShipmentCreateResponse, ErrorCode> result = this.shipmentPort.ship(shipmentCreateCommand());

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE, result.getFailure());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRejectShipmentWhenDestinationCountryIsUnavailable() {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(TenantShipmentConfiguration.defaults());
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);

        final Result<ShipmentCreateResponse, ErrorCode> result = this.shipmentPort.ship(shipmentCreateCommand());

        assertTrue(result.isFailure());
        assertEquals(ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE, result.getFailure());
    }

    @Test
    void shouldRejectStandardShipmentWithoutSendingDepartment() {
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId())
                .thenThrow(new IllegalStateException("Department context is required"));

        assertThrows(IllegalStateException.class, () -> this.shipmentPort.ship(shipmentCreateCommand()));
        verify(this.shipmentRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldCancelShipmentAndPublishEvent() {
        final Shipment shipment = shipment();
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration())
                .thenReturn(TenantShipmentConfiguration.defaults());
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.cancel(shipmentId());

        assertEquals(ShipmentStatus.CANCELED, shipment.getShipmentStatus());
        assertTrue(shipment.getLocked());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        verify(this.domainEventPublisher).publish(any(ShipmentCanceled.class));
    }

    @Test
    void shouldChangeSenderAndPublishEvent() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party newSender =
                com.warehouse.shipment.domain.vo.Party.builder().firstName("Anna").build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.postalCodeServicePort.findCountryCode(null, null)).thenReturn(Optional.of(CountryCode.PL));

        this.shipmentPort.changePersonTo(newSender, PersonType.SENDER, shipmentId());

        assertEquals("Anna", shipment.getSender().getFirstName());
        assertEquals(CountryCode.PL, shipment.getSender().getCountryCode());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        verify(this.domainEventPublisher).publish(
                any(ShipmentSenderChanged.class));
    }

    @Test
    void shouldChangeRecipientWithoutDestinationChangeWhenAddressIsUnchanged() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party newRecipient = recipient();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.changePersonTo(newRecipient, PersonType.RECIPIENT, shipmentId());

        assertEquals(newRecipient.getEmail(), shipment.getRecipient().getEmail());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        verify(this.domainEventPublisher).publish(any(ShipmentRecipientChanged.class));
        verify(this.domainEventPublisher, never()).publish(any(ShipmentDestinationChanged.class));
    }

    @Test
    void shouldPublishDestinationChangeWithNewRecipientWhenRecipientCityChanges() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party newRecipient =
                com.warehouse.shipment.domain.vo.Party.builder().firstName("Jan").city("Poznan").build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.postalCodeServicePort.findCountryCode(null, "Poznan")).thenReturn(Optional.of(CountryCode.PL));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(new DepartmentId(8L)));

        this.shipmentPort.changePersonTo(newRecipient, PersonType.RECIPIENT, shipmentId());

        assertEquals("Jan", shipment.getRecipient().getFirstName());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        assertEquals("Poznan", publishedEvent(ShipmentDestinationChanged.class).getSnapshot().recipient().getCity());
    }

    @Test
    void shouldPublishResolvedDestinationDepartmentWhenRecipientChanges() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party newRecipient =
                com.warehouse.shipment.domain.vo.Party.builder().firstName("Jan").city("Poznan").build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.postalCodeServicePort.findCountryCode(null, "Poznan")).thenReturn(Optional.of(CountryCode.PL));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(new DepartmentId(8L)));

        this.shipmentPort.changePersonTo(newRecipient, PersonType.RECIPIENT, shipmentId());

        assertEquals(new DepartmentId(8L),
                publishedEvent(ShipmentDestinationChanged.class).getDestinationDepartmentId());
    }

    @Test
    void shouldRejectRecipientChangeWhenNoDepartmentServesNewAddress() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party newRecipient =
                com.warehouse.shipment.domain.vo.Party.builder().firstName("Jan").city("Poznan").build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.postalCodeServicePort.findCountryCode(null, "Poznan")).thenReturn(Optional.of(CountryCode.PL));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(null));

        final ShipmentRequestRejectedException exception = assertThrows(ShipmentRequestRejectedException.class,
                () -> this.shipmentPort.changePersonTo(newRecipient, PersonType.RECIPIENT, shipmentId()));

        assertEquals(ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE, exception.getErrorCode());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(this.domainEventPublisher);
    }

    @Test
    void shouldRejectRecipientChangeWhenNewAddressIsNotFound() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party newRecipient =
                com.warehouse.shipment.domain.vo.Party.builder().firstName("Jan").city("Poznan").build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.postalCodeServicePort.findCountryCode(null, "Poznan")).thenReturn(Optional.of(CountryCode.PL));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.failure(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND));

        final ShipmentRequestRejectedException exception = assertThrows(ShipmentRequestRejectedException.class,
                () -> this.shipmentPort.changePersonTo(newRecipient, PersonType.RECIPIENT, shipmentId()));

        assertEquals(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND, exception.getErrorCode());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(this.domainEventPublisher);
    }

    @Test
    void shouldPublishDestinationChangeWhenRecipientStreetChangesWithinCity() {
        final Shipment shipment = shipment();
        final com.warehouse.shipment.domain.vo.Party current = shipment.getRecipient();
        final com.warehouse.shipment.domain.vo.Party newRecipient = com.warehouse.shipment.domain.vo.Party.builder()
                .firstName("Jan").city(current.getCity()).postalCode(current.getPostalCode())
                .street(current.getStreet() + " 2").build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(new DepartmentId(8L)));

        this.shipmentPort.changePersonTo(newRecipient, PersonType.RECIPIENT, shipmentId());

        assertEquals(newRecipient.getStreet(),
                publishedEvent(ShipmentDestinationChanged.class).getSnapshot().recipient().getStreet());
    }

    @Test
    void shouldLoadShipmentByTrackingNumber() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-10");
        final Shipment shipment = shipment();
        when(this.shipmentRepository.findByTrackingNumber(trackingNumber)).thenReturn(shipment);

        final ShipmentResult result = this.shipmentPort.loadShipment(trackingNumber);

        assertEquals(shipment.snapshot(), result.snapshot());
    }

    @Test
    void shouldFindShipmentForReturnRequestWithItsDestinationDepartment() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-RET-1");
        final Shipment shipment = shipment();
        when(this.shipmentRepository.findAllByTrackingNumbers(List.of(trackingNumber))).thenReturn(List.of(shipment));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(new DepartmentId(3L)));

        final ShipmentReturnRequestResult result = this.shipmentPort.findForReturnRequest(trackingNumber).orElseThrow();

        assertEquals(shipment.snapshot(), result.snapshot());
        assertEquals(new DepartmentId(3L), result.destinationDepartmentId());
    }

    @Test
    void shouldNotFindShipmentForReturnRequestWithoutDestinationDepartment() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-RET-1");
        when(this.shipmentRepository.findAllByTrackingNumbers(List.of(trackingNumber))).thenReturn(List.of(shipment()));
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(null));

        assertTrue(this.shipmentPort.findForReturnRequest(trackingNumber).isEmpty());
    }

    @Test
    void shouldNotFindShipmentForReturnRequestWhenTenantHasNoSuchShipment() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-RET-1");
        when(this.shipmentRepository.findAllByTrackingNumbers(List.of(trackingNumber))).thenReturn(List.of());

        assertTrue(this.shipmentPort.findForReturnRequest(trackingNumber).isEmpty());
    }

    @Test
    void shouldLoadShipmentWithRouteLogAndCheckForExistingReturn() {
        final Shipment shipment = shipment();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.routeLogService.findByShipmentId(shipmentId())).thenReturn(Optional.empty());

        final ShipmentRouteLog routeLog = this.shipmentPort.loadShipmentWithRouteLog(shipmentId());

        assertEquals(shipment.snapshot(), routeLog.shipment().snapshot());
        assertNull(routeLog.routeLog());
        assertNull(routeLog.returnPackage());
        verify(this.returningServicePort).findReturnByShipmentId(shipmentId());
    }

    @Test
    void shouldIncludeReturnInShipmentDetailsById() {
        final Shipment shipment = returnedShipment();
        final ReturnDetailsDto details = returnDetails(new ReturnId(123L));
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.returningServicePort.findReturnByShipmentId(shipmentId())).thenReturn(Optional.of(details));

        final ShipmentRouteLog result = this.shipmentPort.loadShipmentWithRouteLog(shipmentId());

        assertEquals(shipment.snapshot(), result.shipment().snapshot());
        assertSame(details, result.returnPackage());
    }

    @Test
    void shouldIncludeReturnInShipmentDetailsByTrackingNumber() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-10");
        final Shipment shipment = returnedShipment();
        final ReturnDetailsDto details = returnDetails(new ReturnId(123L));
        when(this.shipmentRepository.findByTrackingNumber(trackingNumber)).thenReturn(shipment);
        when(this.returningServicePort.findReturnByShipmentId(shipmentId())).thenReturn(Optional.of(details));

        final ShipmentRouteLog result = this.shipmentPort.loadShipmentWithRouteLog(trackingNumber);

        assertSame(details, result.returnPackage());
        verify(this.returningServicePort).findReturnByShipmentId(shipmentId());
    }

    @Test
    void shouldChangeShipmentTypeWithRelatedShipment() {
        final Shipment shipment = shipment();
        final ShipmentId relatedShipmentId = new ShipmentId(22L);
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.changeShipmentTypeTo(shipmentId(), ShipmentType.CHILD, relatedShipmentId);

        assertEquals(ShipmentType.CHILD, shipment.getShipmentType());
        assertEquals(relatedShipmentId, shipment.getShipmentRelatedId());
        assertEquals(ShipmentStatus.REDIRECT, shipment.getShipmentStatus());
        assertTrue(shipment.getLocked());
        verify(this.shipmentRepository).createOrUpdate(shipment);
    }

    @Test
    void shouldMarkUnpaidShipmentAsPaidAndPublishChange() {
        final Shipment shipment = unpaidShipment();
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(55L))).thenReturn(Optional.of(shipment));

        this.shipmentPort.markAsPaid(new PriceQuoteId(55L));

        assertEquals(PaymentState.PAID, shipment.getPaymentState());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        verify(this.domainEventPublisher).publish(any(ShipmentChanged.class));
    }

    @Test
    void shouldIgnoreMarkAsPaidForAlreadyPaidShipment() {
        final Shipment shipment = unpaidShipment();
        shipment.markAsPaid();
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(55L))).thenReturn(Optional.of(shipment));

        this.shipmentPort.markAsPaid(new PriceQuoteId(55L));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldNotSaveCanceledShipmentWhenPriceQuoteIsPaid() {
        final Shipment shipment = unpaidShipment();
        shipment.markAsCanceledWithoutPolicy(CancellationReason.CUSTOMER_REQUEST, LocalDateTime.now());
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(55L))).thenReturn(Optional.of(shipment));

        this.shipmentPort.markAsPaid(new PriceQuoteId(55L));

        assertEquals(PaymentState.UNPAID, shipment.getPaymentState());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any());
        verify(this.logger).warn(any(String.class), any(Object.class));
    }

    @Test
    void shouldIgnorePaidPriceQuoteWithoutShipment() {
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(77L))).thenReturn(Optional.empty());

        this.shipmentPort.markAsPaid(new PriceQuoteId(77L));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldAcceptFoundLostShipmentInDepartmentAndPublishStatusChange() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId())
                .shipmentStatus(ShipmentStatus.LOST).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.notifyAcceptedAfterFound(shipmentId());

        assertEquals(ShipmentStatus.ACCEPTED, shipment.getShipmentStatus());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        final ArgumentCaptor<com.warehouse.shipment.domain.event.ShipmentStatusChanged> event =
                ArgumentCaptor.forClass(com.warehouse.shipment.domain.event.ShipmentStatusChanged.class);
        verify(this.domainEventPublisher).publish(event.capture());
        assertEquals(ShipmentStatus.LOST, event.getValue().getPreviousSnapshot().orElseThrow().shipmentStatus());
        assertEquals(ShipmentStatus.ACCEPTED, event.getValue().getSnapshot().shipmentStatus());
    }

    @Test
    void shouldRejectManualStatusChangeWhileIncidentIsOpen() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId())
                .shipmentStatus(ShipmentStatus.ACCEPTED).incidentOpen(true).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        assertThrows(com.warehouse.shipment.domain.exception.ShipmentModificationException.class,
                () -> this.shipmentPort.changeShipmentStatusManually(
                        new ShipmentStatusRequest(shipmentId(), ShipmentStatus.LOST)));

        assertEquals(ShipmentStatus.ACCEPTED, shipment.getShipmentStatus());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldChangeStatusManuallyWithoutOpenIncident() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId())
                .shipmentStatus(ShipmentStatus.ACCEPTED).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.changeShipmentStatusManually(new ShipmentStatusRequest(shipmentId(), ShipmentStatus.LOST));

        assertEquals(ShipmentStatus.LOST, shipment.getShipmentStatus());
        verify(this.shipmentRepository).createOrUpdate(shipment);
    }

    @Test
    void shouldOpenIncidentOnShipment() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId()).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.notifyIncidentOpened(shipmentId());

        assertTrue(shipment.isIncidentOpen());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        final ArgumentCaptor<com.warehouse.shipment.domain.event.ShipmentIncidentOpened> event =
                ArgumentCaptor.forClass(com.warehouse.shipment.domain.event.ShipmentIncidentOpened.class);
        verify(this.domainEventPublisher).publish(event.capture());
        assertTrue(event.getValue().getSnapshot().incidentOpen());
    }

    @Test
    void shouldIgnoreOpeningIncidentThatIsAlreadyOpen() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId()).incidentOpen(true).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.notifyIncidentOpened(shipmentId());

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(this.domainEventPublisher);
    }

    @Test
    void shouldCloseIncidentOnShipment() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId()).incidentOpen(true).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.notifyIncidentClosed(shipmentId());

        assertFalse(shipment.isIncidentOpen());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        final ArgumentCaptor<com.warehouse.shipment.domain.event.ShipmentIncidentClosed> event =
                ArgumentCaptor.forClass(com.warehouse.shipment.domain.event.ShipmentIncidentClosed.class);
        verify(this.domainEventPublisher).publish(event.capture());
        assertFalse(event.getValue().getSnapshot().incidentOpen());
    }

    @Test
    void shouldIgnoreFoundShipmentThatWasNotLost() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(shipmentId())
                .shipmentStatus(ShipmentStatus.OUT_FOR_DELIVERY).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.notifyAcceptedAfterFound(shipmentId());

        assertEquals(ShipmentStatus.OUT_FOR_DELIVERY, shipment.getShipmentStatus());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verifyNoInteractions(this.domainEventPublisher);
    }

    @Test
    void shouldCancelUnpaidDraftShipmentForExpiredPayment() {
        final Shipment shipment = unpaidShipment();
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(55L))).thenReturn(Optional.of(shipment));

        this.shipmentPort.cancelForExpiredPayment(new PriceQuoteId(55L));

        assertEquals(ShipmentStatus.CANCELED, shipment.getShipmentStatus());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        final ArgumentCaptor<ShipmentCanceled> event = ArgumentCaptor.forClass(ShipmentCanceled.class);
        verify(this.domainEventPublisher).publish(event.capture());
        assertEquals(ShipmentStatus.CREATED, event.getValue().getPreviousSnapshot().orElseThrow().shipmentStatus());
        assertEquals(ShipmentStatus.CANCELED, event.getValue().getSnapshot().shipmentStatus());
    }

    @Test
    void shouldIgnoreExpiredPaymentOfAlreadyCanceledShipment() {
        final Shipment shipment = unpaidShipment();
        shipment.cancelForExpiredPayment(java.time.LocalDateTime.now());
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(55L))).thenReturn(Optional.of(shipment));

        this.shipmentPort.cancelForExpiredPayment(new PriceQuoteId(55L));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldIgnoreExpiredPaymentWithoutShipment() {
        when(this.shipmentRepository.findByPriceQuoteId(new PriceQuoteId(77L))).thenReturn(Optional.empty());

        this.shipmentPort.cancelForExpiredPayment(new PriceQuoteId(77L));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldLockShipmentAndPublishEvent() {
        final Shipment shipment = shipment();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.lockShipment(shipmentId());

        assertTrue(shipment.getLocked());
        verify(this.shipmentRepository).createOrUpdate(shipment);
        verify(this.domainEventPublisher).publish(any(ShipmentLocked.class));
    }

    @Test
    void shouldPublishCreatedEventWithoutRouteWhenReturningShipmentToSender() {
        final ShipmentId returnedShipmentId = new ShipmentId(2L);
        final Shipment shipment = sourceShipment(ShipmentStatus.RETURN, ShipmentType.PARENT, returnedShipmentId);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-RETURN"));

        this.shipmentPort.returnToSender(shipmentId());

        final ShipmentCreated created = publishedEvent(ShipmentCreated.class);
        assertEquals(returnedShipmentId, created.getSnapshot().shipmentId());
        assertTrue(created.getDeliveryPlan().isEmpty());
    }

    @Test
    void shouldUseSourceOriginDepartmentAsDestinationOfShipmentReturnedToSender() {
        final ShipmentId returnedShipmentId = new ShipmentId(2L);
        final Shipment shipment = sourceShipment(ShipmentStatus.RETURN, ShipmentType.PARENT, returnedShipmentId);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        final DepartmentId sourceOriginDepartmentId = new DepartmentId(4L);
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.shipmentReadModelRepository.findDeliveryDetails(shipmentId())).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(sourceOriginDepartmentId, new DepartmentId(8L), null, null, null)));
        when(this.departmentServicePort.isActive(sourceOriginDepartmentId)).thenReturn(true);
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), eq(sourceOriginDepartmentId)))
                .thenReturn(new TrackingNumber("KT1-RETURN"));

        this.shipmentPort.returnToSender(shipmentId());

        final ShipmentCreated created = publishedEvent(ShipmentCreated.class);
        assertEquals("KT1-RETURN", created.getSnapshot().trackingNumber().value());
        assertEquals(Optional.of(new ShipmentDerivation(shipmentId(), ShipmentDerivationType.RETURN,
                sourceOriginDepartmentId)), created.getDerivation());
    }

    @Test
    void shouldUseSourceDestinationDepartmentAsDestinationOfRedirectedShipment() {
        final Shipment shipment = sourceShipment(ShipmentStatus.REDIRECT, ShipmentType.CHILD, new ShipmentId(2L));
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        final DepartmentId sourceDestinationDepartmentId = new DepartmentId(8L);
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.shipmentReadModelRepository.findDeliveryDetails(shipmentId())).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(new DepartmentId(4L), sourceDestinationDepartmentId, null, null, null)));
        when(this.departmentServicePort.isActive(sourceDestinationDepartmentId)).thenReturn(true);
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), eq(sourceDestinationDepartmentId)))
                .thenReturn(new TrackingNumber("WR1-REDIRECT"));

        this.shipmentPort.redirectShipmentToSender(shipmentId());

        assertEquals(Optional.of(new ShipmentDerivation(shipmentId(), ShipmentDerivationType.REDIRECT,
                sourceDestinationDepartmentId)), publishedEvent(ShipmentCreated.class).getDerivation());
    }

    @Test
    void shouldCreatePlannedReturnShipmentDraftAndPublishCreatedEvent() {
        final Shipment shipment = DataTestCreator.shipment(null, false);
        shipment.markAsDelivered();
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-RETURN-DRAFT"));

        final ShipmentId draftShipmentId = this.shipmentPort.createReturnShipmentDraft(shipmentId());

        final ShipmentCreated created = publishedEvent(ShipmentCreated.class);
        assertEquals(draftShipmentId, created.getSnapshot().shipmentId());
        assertEquals(ShipmentStatus.PLANNED, created.getSnapshot().shipmentStatus());
        final ArgumentCaptor<Shipment> savedShipment = ArgumentCaptor.forClass(Shipment.class);
        verify(this.shipmentRepository, times(2)).createOrUpdate(savedShipment.capture());
        assertEquals(draftShipmentId, savedShipment.getAllValues().get(0).getShipmentId());
        assertNotSame(shipment, savedShipment.getAllValues().get(0));
        assertSame(shipment, savedShipment.getAllValues().get(1));
        assertEquals(ShipmentType.PARENT, savedShipment.getAllValues().get(0).getShipmentType());
        assertEquals(ShipmentStatus.DELIVERY, shipment.getShipmentStatus());
        assertEquals(ShipmentType.CHILD, shipment.getShipmentType());
        assertEquals(draftShipmentId, shipment.getShipmentRelatedId());
        assertEquals(draftShipmentId, publishedEvent(ShipmentTypeChanged.class).getSnapshot().shipmentRelatedId());
    }

    @Test
    void shouldAssignNewDeliveringDepartmentToReturnOfDeliveredShipmentWhenOriginDepartmentWasArchived() {
        final Shipment shipment = DataTestCreator.shipment(null, false);
        shipment.markAsDelivered();
        final String originalSenderCity = shipment.getSender().getCity();
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        final DepartmentId archivedOriginDepartmentId = new DepartmentId(4L);
        final DepartmentId newDeliveringDepartmentId = new DepartmentId(9L);
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.shipmentReadModelRepository.findDeliveryDetails(shipmentId())).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(archivedOriginDepartmentId, new DepartmentId(8L), null, null, null)));
        when(this.departmentServicePort.isActive(archivedOriginDepartmentId)).thenReturn(false);
        final ArgumentCaptor<Address> returnRecipientAddress = ArgumentCaptor.forClass(Address.class);
        when(this.destinationDepartmentResolver.resolve(returnRecipientAddress.capture()))
                .thenReturn(Result.success(newDeliveringDepartmentId));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), eq(newDeliveringDepartmentId)))
                .thenReturn(new TrackingNumber("WR1-RETURN"));

        this.shipmentPort.createReturnShipmentDraft(shipmentId());

        final ShipmentCreated created = publishedEvent(ShipmentCreated.class);
        assertEquals(Optional.of(new ShipmentDerivation(shipmentId(), ShipmentDerivationType.RETURN,
                newDeliveringDepartmentId)), created.getDerivation());
        assertEquals("WR1-RETURN", created.getSnapshot().trackingNumber().value());
        assertEquals(originalSenderCity, returnRecipientAddress.getValue().getCity());
    }

    @Test
    void shouldAssignNewDeliveringDepartmentToShipmentReturnedToSenderWhenOriginDepartmentWasDeleted() {
        final ShipmentId returnedShipmentId = new ShipmentId(2L);
        final Shipment shipment = sourceShipment(ShipmentStatus.RETURN, ShipmentType.PARENT, returnedShipmentId);
        final TenantShipmentConfiguration configuration = permissiveConfiguration();
        final DepartmentId deletedOriginDepartmentId = new DepartmentId(4L);
        final DepartmentId newDeliveringDepartmentId = new DepartmentId(9L);
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.shipmentReadModelRepository.findDeliveryDetails(shipmentId())).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(deletedOriginDepartmentId, new DepartmentId(8L), null, null, null)));
        when(this.departmentServicePort.isActive(deletedOriginDepartmentId)).thenReturn(false);
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(newDeliveringDepartmentId));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), eq(newDeliveringDepartmentId)))
                .thenReturn(new TrackingNumber("WR1-RETURN"));

        this.shipmentPort.returnToSender(shipmentId());

        assertEquals(Optional.of(new ShipmentDerivation(shipmentId(), ShipmentDerivationType.RETURN,
                newDeliveringDepartmentId)), publishedEvent(ShipmentCreated.class).getDerivation());
    }

    @Test
    void shouldResolveDeliveringDepartmentOfLinkedReturnShipmentForDelivery() {
        final ShipmentId returnShipmentId = new ShipmentId(2L);
        final Shipment returnShipment = DataTestCreator.shipment(null, false);
        final Shipment sourceShipment = DataTestCreator.shipment(returnShipmentId, false);
        sourceShipment.markAsDelivered();
        sourceShipment.notifyShipmentReturned(returnShipmentId);
        final DepartmentId archivedOriginDepartmentId = new DepartmentId(4L);
        when(this.shipmentRepository.findById(returnShipmentId)).thenReturn(returnShipment);
        when(this.shipmentRepository.findSourceShipment(returnShipment)).thenReturn(Optional.of(sourceShipment));
        when(this.shipmentReadModelRepository.findDeliveryDetails(sourceShipment.getShipmentId())).thenReturn(
                Optional.of(new ShipmentDeliveryDetails(archivedOriginDepartmentId, new DepartmentId(8L), null, null,
                        null)));
        when(this.departmentServicePort.isActive(archivedOriginDepartmentId)).thenReturn(false);
        when(this.destinationDepartmentResolver.resolve(any())).thenReturn(Result.success(new DepartmentId(9L)));

        assertEquals(Optional.of(new DepartmentId(9L)),
                this.shipmentPort.resolveDerivedDestinationDepartment(returnShipmentId));
    }

    @Test
    void shouldFindSourceShipmentByRelatedShipmentId() {
        final ShipmentId returnedShipmentId = new ShipmentId(2L);
        final Shipment sourceShipment = DataTestCreator.shipment(returnedShipmentId, false);
        final Shipment returnedShipment = ShipmentFixture.builder().shipmentId(returnedShipmentId).build();
        when(this.shipmentRepository.findAllByIds(List.of(returnedShipmentId))).thenReturn(List.of(returnedShipment));
        when(this.shipmentRepository.findSourceShipment(returnedShipment)).thenReturn(Optional.of(sourceShipment));

        final Optional<ShipmentResult> result = this.shipmentPort.findSourceShipment(returnedShipmentId);

        assertTrue(result.isPresent());
        assertEquals(sourceShipment.getShipmentId(), result.get().snapshot().shipmentId());
    }

    @Test
    void shouldFindNoSourceShipmentOfUnknownShipment() {
        when(this.shipmentRepository.findAllByIds(List.of(new ShipmentId(404L)))).thenReturn(List.of());

        assertTrue(this.shipmentPort.findSourceShipment(new ShipmentId(404L)).isEmpty());
        verify(this.shipmentRepository, never()).findSourceShipment(any());
    }

    @Test
    void shouldPublishAcceptanceWhenShipmentIsAcceptedInDepartment() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-10");
        final Shipment shipment = shipment();
        shipment.notifyShipmentSent();
        when(this.shipmentRepository.findByTrackingNumber(trackingNumber)).thenReturn(shipment);

        this.shipmentPort.acceptShipmentInDepartment(trackingNumber);

        final ShipmentAcceptedInDepartment event = publishedEvent(ShipmentAcceptedInDepartment.class);
        assertEquals(ShipmentStatus.SENT, event.getPreviousSnapshot().orElseThrow().shipmentStatus());
        assertEquals(ShipmentStatus.ACCEPTED, event.getSnapshot().shipmentStatus());
    }

    @Test
    void shouldHandOverShipmentWhenShipmentWasSent() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-10");
        final Shipment shipment = shipment();
        shipment.notifyShipmentSent();
        when(this.shipmentRepository.findByTrackingNumber(trackingNumber)).thenReturn(shipment);

        final ShipmentResult result = this.shipmentPort.handOverShipment(
                new ShipmentHandoverCommand(trackingNumber, new SignatureId(55L), NEIGHBOUR_RECEIPT));

        final ShipmentHandedOver event = publishedEvent(ShipmentHandedOver.class);
        assertEquals(new SignatureId(55L), event.getSignatureId());
        assertEquals(NEIGHBOUR_RECEIPT, event.getHandoverReceipt());
        assertEquals(ShipmentStatus.HANDOVER, shipment.getShipmentStatus());
        assertEquals(ShipmentStatus.HANDOVER, result.snapshot().shipmentStatus());
        assertEquals(ShipmentStatus.SENT, event.getPreviousSnapshot().orElseThrow().shipmentStatus());
        assertEquals(ShipmentStatus.HANDOVER, event.getSnapshot().shipmentStatus());
        final InOrder inOrder = inOrder(this.shipmentRepository, this.domainEventPublisher);
        inOrder.verify(this.shipmentRepository).createOrUpdate(shipment);
        inOrder.verify(this.domainEventPublisher).publish(event);
    }

    @Test
    void shouldNotSaveOrPublishWhenShipmentWasAlreadyHandedOver() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-10");
        final Shipment shipment = shipment();
        shipment.notifyShipmentSent();
        shipment.handOver();
        when(this.shipmentRepository.findByTrackingNumber(trackingNumber)).thenReturn(shipment);

        final ShipmentResult result = this.shipmentPort.handOverShipment(new ShipmentHandoverCommand(trackingNumber, null, RECIPIENT_RECEIPT));

        assertEquals(ShipmentStatus.HANDOVER, result.snapshot().shipmentStatus());
        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any(DomainEvent.class));
    }

    @Test
    void shouldRejectHandOverWhenShipmentWasNotSent() {
        final TrackingNumber trackingNumber = new TrackingNumber("PLANNED-TRACKING-NUMBER");
        when(this.shipmentRepository.findByTrackingNumber(trackingNumber)).thenReturn(plannedShipment());

        assertThrows(com.warehouse.shipment.domain.exception.ShipmentModificationException.class,
                () -> this.shipmentPort.handOverShipment(new ShipmentHandoverCommand(trackingNumber, null, RECIPIENT_RECEIPT)));

        verify(this.shipmentRepository, never()).createOrUpdate(any());
        verify(this.domainEventPublisher, never()).publish(any(DomainEvent.class));
    }

    @Test
    void shouldChangeShipmentStatusToHandover() {
        final Shipment shipment = shipment();
        shipment.notifyShipmentSent();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        this.shipmentPort.changeShipmentStatusTo(new ShipmentStatusRequest(shipmentId(), ShipmentStatus.HANDOVER));

        assertEquals(ShipmentStatus.HANDOVER, shipment.getShipmentStatus());
        verify(this.shipmentRepository).createOrUpdate(shipment);
    }

    private ShipmentDeliveryPlan publishedDeliveryPlan() {
        return publishedEvent(ShipmentCreated.class).getDeliveryPlan().orElseThrow();
    }

    private <T extends DomainEvent> T publishedEvent(final Class<T> eventType) {
        final ArgumentCaptor<DomainEvent> eventCaptor = ArgumentCaptor.forClass(DomainEvent.class);
        verify(this.domainEventPublisher, atLeastOnce()).publish(eventCaptor.capture());
        return eventCaptor.getAllValues().stream()
                .filter(eventType::isInstance)
                .map(eventType::cast)
                .findFirst()
                .orElseThrow();
    }

    private ShipmentCreateCommand shipmentCreateCommand() {
        final ShipmentCreateCommand command = new ShipmentCreateCommand(
                recipient(),
                sender(),
                ShipmentPriority.MEDIUM
        );
        command.setDimensions(new Dimensions(new java.math.BigDecimal("20"), new java.math.BigDecimal("20"),
                new java.math.BigDecimal("20"), LengthUnit.CM));
        command.setWeight(new Weight(new java.math.BigDecimal("5"), WeightUnit.KG));
        return command;
    }

    private Shipment unpaidShipment() {
        return ShipmentFixture.builder()
                .shipmentId(shipmentId())
                .sender(sender())
                .recipient(recipient())
                .price(DataTestCreator.money())
                .shipmentPriority(ShipmentPriority.MEDIUM)
                .trackingNumber(trackingNumber())
                .dimensions(new Dimensions(new java.math.BigDecimal("20"), new java.math.BigDecimal("20"),
                        new java.math.BigDecimal("20"), LengthUnit.CM))
                .weight(new Weight(new java.math.BigDecimal("5"), WeightUnit.KG))
                .paymentState(PaymentState.UNPAID)
                .priceQuoteId(new PriceQuoteId(55L))
                .build();
    }

    private Shipment sourceShipment(final ShipmentStatus shipmentStatus, final ShipmentType shipmentType,
                                    final ShipmentId relatedShipmentId) {
        return ShipmentFixture.builder()
                .shipmentId(shipmentId())
                .sender(sender())
                .recipient(recipient())
                .shipmentStatus(shipmentStatus)
                .shipmentType(shipmentType)
                .shipmentRelatedId(relatedShipmentId)
                .price(DataTestCreator.money())
                .locked(true)
                .shipmentPriority(ShipmentPriority.MEDIUM)
                .trackingNumber(trackingNumber())
                .build();
    }

    private Shipment plannedShipment() {
        return ShipmentFixture.builder()
                .shipmentId(shipmentId())
                .sender(sender())
                .recipient(recipient())
                .price(DataTestCreator.money())
                .shipmentPriority(ShipmentPriority.MEDIUM)
                .trackingNumber(new TrackingNumber("PLANNED-TRACKING-NUMBER"))
                .shipmentStatus(ShipmentStatus.PLANNED)
                .build();
    }

    private Shipment returnedShipment() {
        final Shipment shipment = shipment();
        shipment.markAsDelivered();
        shipment.notifyShipmentReturned(new ShipmentId(20L));
        return shipment;
    }

    private ReturnDetailsDto returnDetails(final ReturnId returnId) {
        return new ReturnDetailsDto(new LongValueDto(returnId.getId()), new LongValueDto(shipmentId().getValue()),
                null, null, null, "Damaged package", com.warehouse.commonassets.enumeration.ReturnStatus.CREATED,
                new StringValueDto("TOKEN"), new DepartmentId(1L), new DepartmentId(1L),
                new StringValueDto("KT1"), new StringValueDto("KT1"), new LongValueDto(1L), new LongValueDto(2L),
                null, null, new StringValueDto("DAMAGED"), new TenantId(77L), null, null);
    }

    private TenantShipmentConfiguration permissiveConfiguration() {
        final TenantShipmentConfiguration defaults = TenantShipmentConfiguration.defaults();
        return new TenantShipmentConfiguration(
                defaults.validationRules(),
                defaults.labelSettings(),
                new ShipmentLimits(0, 0, 0, 0, 0, 0, true),
                defaults.workflowSettings(),
                defaults.trackingNumberRule(),
                defaults.notificationSettings(),
                true,
                EnumSet.allOf(Feature.class)
        );
    }

    private Shipment shippedWith(final TenantShipmentConfiguration configuration,
                                 final ShipmentCreateCommand command) {
        when(this.shipmentConfigurationPort.getCurrentTenantShipmentConfiguration()).thenReturn(configuration);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.PL)).thenReturn(true);
        when(this.departmentCountryAvailabilityService.isCountryAvailable(CountryCode.DE)).thenReturn(true);
        when(this.tenantContextProvider.currentDepartmentId()).thenReturn(new DepartmentId(9L));
        when(this.trackingNumberGenerationService.generate(eq(configuration.workflowSettings()),
                eq(configuration.trackingNumberRule()), any(ShipmentId.class), any()))
                .thenReturn(new TrackingNumber("MGR-100"));

        assertTrue(this.shipmentPort.ship(command).isSuccess());

        final ArgumentCaptor<Shipment> shipmentCaptor = ArgumentCaptor.forClass(Shipment.class);
        verify(this.shipmentRepository).createOrUpdate(shipmentCaptor.capture());
        return shipmentCaptor.getValue();
    }

    private TenantShipmentConfiguration senderReferenceConfiguration(final boolean requireSenderReference) {
        final TenantShipmentConfiguration permissive = permissiveConfiguration();
        final ShipmentValidationRules rules = permissive.validationRules();
        return new TenantShipmentConfiguration(
                new ShipmentValidationRules(rules.validateAddressData(),
                        requireSenderReference, rules.validatePostalCode()),
                permissive.labelSettings(),
                permissive.limits(),
                permissive.workflowSettings(),
                permissive.trackingNumberRule(),
                permissive.notificationSettings(),
                permissive.paymentsEnabled(),
                permissive.features()
        );
    }

    private TenantShipmentConfiguration paymentsDisabledConfiguration() {
        final TenantShipmentConfiguration enabled = permissiveConfiguration();
        return new TenantShipmentConfiguration(
                enabled.validationRules(),
                enabled.labelSettings(),
                enabled.limits(),
                enabled.workflowSettings(),
                enabled.trackingNumberRule(),
                enabled.notificationSettings(),
                false,
                enabled.features()
        );
    }


    @Test
    void shouldCancelLinkedReturnShipmentAndPublishReadModelChangeOnce() {
        final Shipment shipment = shipment();
        when(shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        shipmentPort.notifyShipmentReturnCanceled(shipmentId());

        assertEquals(ShipmentStatus.CANCELED, shipment.getShipmentStatus());
        assertTrue(shipment.getLocked());
        verify(shipmentRepository, times(1)).createOrUpdate(shipment);
        verify(domainEventPublisher, times(1)).publish(any(com.warehouse.shipment.domain.event.ShipmentCanceled.class));
    }

    @Test
    void shouldCollectReturnShipmentWhenOriginalReturned() {
        final ShipmentId returnShipmentId = new ShipmentId(2L);
        final Shipment original = shipment();
        original.markAsDelivered();
        final Shipment returnShipment = ShipmentFixture.builder().shipmentId(returnShipmentId)
                .shipmentStatus(ShipmentStatus.PLANNED).paymentState(PaymentState.NOT_REQUIRED).build();
        when(this.shipmentRepository.findById(shipmentId())).thenReturn(original);
        when(this.shipmentRepository.findById(returnShipmentId)).thenReturn(returnShipment);

        this.shipmentPort.returnShipment(shipmentId(), returnShipmentId);

        assertEquals(ShipmentStatus.COLLECTED, returnShipment.getShipmentStatus());
        assertEquals(ShipmentStatus.RETURN, original.getShipmentStatus());
        verify(this.shipmentRepository).createOrUpdate(returnShipment);
        verify(this.shipmentRepository).createOrUpdate(original);
        verify(this.domainEventPublisher, times(2)).publish(any(ShipmentStatusChanged.class));
    }

    @Test
    void shouldLeaveOriginalUntouchedWhenReturnShipmentNotDraft() {
        final ShipmentId returnShipmentId = new ShipmentId(2L);
        final Shipment original = shipment();
        original.markAsDelivered();
        final Shipment returnShipment = ShipmentFixture.builder().shipmentId(returnShipmentId)
                .shipmentStatus(ShipmentStatus.COLLECTED).paymentState(PaymentState.NOT_REQUIRED).build();
        when(this.shipmentRepository.findById(returnShipmentId)).thenReturn(returnShipment);

        assertThrows(com.warehouse.shipment.domain.exception.ShipmentModificationException.class,
                () -> this.shipmentPort.returnShipment(shipmentId(), returnShipmentId));

        assertEquals(ShipmentStatus.DELIVERY, original.getShipmentStatus());
        verify(this.shipmentRepository, never()).createOrUpdate(original);
    }

    @Test
    void shouldRestoreReturnedShipmentAndPublishReadModelChangeOnce() {
        final Shipment shipment = returnedShipment();
        when(shipmentRepository.findById(shipmentId())).thenReturn(shipment);

        shipmentPort.restoreAfterReturnCancellation(shipmentId());

        assertEquals(ShipmentStatus.DELIVERY, shipment.getShipmentStatus());
        verify(shipmentRepository, times(1)).createOrUpdate(shipment);
        verify(domainEventPublisher, times(1)).publish(any(com.warehouse.shipment.domain.event.ShipmentReturnCanceled.class));
    }

    @Test
    void shouldRejectShipmentAndKeepItsOwnIdWhenNoShipmentWasDerived() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(new ShipmentId(1L))
                .trackingNumber(new TrackingNumber("FTM-1")).build();
        givenRejection(shipment);

        final ShipmentRejectionResult result = shipmentPort.rejectShipment(rejection(1L));

        assertEquals(new ShipmentRejectionResult(new ShipmentId(1L), new ShipmentId(1L), new TrackingNumber("FTM-1")),
                result);
    }

    @Test
    void shouldRejectShipmentAndReturnDerivedShipmentWithItsTrackingNumber() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(new ShipmentId(1L))
                .shipmentRelatedId(new ShipmentId(99L)).build();
        givenRejection(shipment);
        when(this.shipmentRepository.findTrackingNumbers(List.of(new ShipmentId(99L))))
                .thenReturn(Map.of(new ShipmentId(99L), new TrackingNumber("FTM-REDIRECT-99")));

        final ShipmentRejectionResult result = shipmentPort.rejectShipment(rejection(1L));

        assertEquals(new ShipmentId(99L), result.newShipmentId());
        assertEquals(new TrackingNumber("FTM-REDIRECT-99"), result.newTrackingNumber());
    }

    @Test
    void shouldRejectShipmentWithoutTrackingNumberWhenDerivedShipmentIsNotStoredYet() {
        final Shipment shipment = ShipmentFixture.builder().shipmentId(new ShipmentId(1L))
                .shipmentRelatedId(new ShipmentId(98L)).build();
        givenRejection(shipment);
        when(this.shipmentRepository.findTrackingNumbers(List.of(new ShipmentId(98L)))).thenReturn(Map.of());

        final ShipmentRejectionResult result = shipmentPort.rejectShipment(rejection(1L));

        assertEquals(new ShipmentId(98L), result.newShipmentId());
        assertNull(result.newTrackingNumber());
    }

    private void givenRejection(final Shipment shipment) {
        final com.warehouse.shipment.application.service.delivery.ShipmentDeliveryStrategy strategy =
                mock(com.warehouse.shipment.application.service.delivery.ShipmentDeliveryStrategy.class);
        when(this.shipmentRepository.findById(shipment.getShipmentId())).thenReturn(shipment);
        when(this.shipmentDeliveryStrategyResolver.resolve(com.warehouse.commonassets.enumeration.DeliveryStatus.REJECTED))
                .thenReturn(strategy);
        when(strategy.process(shipment)).thenReturn(Optional.empty());
    }

    private static com.warehouse.shipment.application.port.primary.command.ShipmentDeliveryCommand rejection(
            final long shipmentId) {
        return new com.warehouse.shipment.application.port.primary.command.ShipmentDeliveryCommand(
                new ShipmentId(shipmentId), DeliveryMethod.COURIER, null,
                com.warehouse.commonassets.enumeration.DeliveryStatus.REJECTED);
    }
}
