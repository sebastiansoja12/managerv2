package com.warehouse.shipment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.PostalCodeServicePort;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.service.AddressValidationService;
import com.warehouse.shipment.domain.service.ShipmentFeatureValidationService;
import com.warehouse.shipment.domain.service.ShipmentStateValidatorServiceImpl;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.LengthUnit;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.WeightUnit;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentLimits;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.ShipmentValidationRules;

class ShipmentCreationValidationServiceTest {

    private static final ShipmentLimits OVERSIZED_ALLOWED = new ShipmentLimits(0, 0, 0, 0, 0, 0, true);

    private static final ShipmentLimits TOO_SMALL = new ShipmentLimits(1, 1, 1, 1, 1, 1, false);

    private static final Set<Feature> ALL_FEATURES = EnumSet.allOf(Feature.class);

    private PostalCodeServicePort postalCodeServicePort;

    private DepartmentServicePort departmentServicePort;

    private ShipmentCreationValidationService service;

    @BeforeEach
    void setUp() {
        this.postalCodeServicePort = mock(PostalCodeServicePort.class);
        this.departmentServicePort = mock(DepartmentServicePort.class);
        this.service = new ShipmentCreationValidationService(
                new ShipmentCountryService(this.postalCodeServicePort,
                        new DepartmentCountryAvailabilityServiceImpl(this.departmentServicePort)),
                new AddressValidationService(), new ShipmentFeatureValidationService(),
                new ShipmentStateValidatorServiceImpl(), this.postalCodeServicePort);
        when(this.postalCodeServicePort.findCountryCode("40-001", "Katowice")).thenReturn(Optional.of(CountryCode.PL));
        when(this.postalCodeServicePort.findCountryCode("10115", "Berlin")).thenReturn(Optional.of(CountryCode.DE));
        when(this.postalCodeServicePort.cityMatches("40-001", "Katowice")).thenReturn(true);
        when(this.postalCodeServicePort.cityMatches("10115", "Berlin")).thenReturn(true);
        when(this.departmentServicePort.existsByCountryCode(any())).thenReturn(true);
    }

    @Test
    void shouldReturnPartiesWithCountriesAndDefaultServiceLevel() {
        final OperatorShipmentConfiguration configuration = configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES);

        final ShipmentCandidate shipment = this.service.validate(command(), configuration).getSuccess();

        assertThat(shipment.sender().getCountryCode()).isEqualTo(CountryCode.PL);
        assertThat(shipment.recipient().getCountryCode()).isEqualTo(CountryCode.DE);
        assertThat(shipment.serviceLevel())
                .isEqualTo(configuration.workflowSettings().defaultServiceLevel());
    }

    @Test
    void shouldKeepRequestedServiceLevel() {
        final ShipmentCreateCommand command = command();
        command.setServiceLevel(ShipmentServiceLevel.EXPRESS);

        assertThat(this.service.validate(command, configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES))
                .getSuccess().serviceLevel()).isEqualTo(ShipmentServiceLevel.EXPRESS);
    }

    @Test
    void shouldStopAtFirstFailure() {
        assertThat(failure(configuration(true, TOO_SMALL, Set.of())))
                .isEqualTo(ErrorCode.SENDER_REFERENCE_REQUIRED);
        verifyNoInteractions(this.postalCodeServicePort, this.departmentServicePort);
    }

    @Test
    void shouldRejectUnknownSenderPostalCode() {
        when(this.postalCodeServicePort.findCountryCode("40-001", "Katowice")).thenReturn(Optional.empty());

        assertThat(failure(configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES)))
                .isEqualTo(ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND);
    }

    @Test
    void shouldRejectUnknownRecipientPostalCode() {
        when(this.postalCodeServicePort.findCountryCode("10115", "Berlin")).thenReturn(Optional.empty());

        assertThat(failure(configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES)))
                .isEqualTo(ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);
        verifyNoInteractions(this.departmentServicePort);
    }

    @Test
    void shouldRejectSenderCityNotMatchingPostalCode() {
        when(this.postalCodeServicePort.cityMatches("40-001", "Katowice")).thenReturn(false);

        assertThat(failure(configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES)))
                .isEqualTo(ErrorCode.SENDER_CITY_POSTAL_CODE_MISMATCH);
    }

    @Test
    void shouldRejectRecipientCityNotMatchingPostalCode() {
        when(this.postalCodeServicePort.cityMatches("10115", "Berlin")).thenReturn(false);

        assertThat(failure(configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES)))
                .isEqualTo(ErrorCode.RECIPIENT_CITY_POSTAL_CODE_MISMATCH);
        verifyNoInteractions(this.departmentServicePort);
    }

    @Test
    void shouldAcceptCityNotMatchingPostalCodeWhenRuleIsDisabled() {
        when(this.postalCodeServicePort.cityMatches(any(), any())).thenReturn(false);

        assertThat(this.service.validate(command(),
                configuration(new ShipmentValidationRules(true, true, false, false), OVERSIZED_ALLOWED, ALL_FEATURES))
                .isSuccess()).isTrue();
    }

    @Test
    void shouldRejectUnavailableSenderCountry() {
        when(this.departmentServicePort.existsByCountryCode(CountryCode.PL)).thenReturn(false);

        assertThat(failure(configuration(false, OVERSIZED_ALLOWED, ALL_FEATURES)))
                .isEqualTo(ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE);
    }

    @Test
    void shouldRejectUnavailableRecipientCountryBeforeCheckingFeatures() {
        when(this.departmentServicePort.existsByCountryCode(CountryCode.DE)).thenReturn(false);

        assertThat(failure(configuration(false, OVERSIZED_ALLOWED, Set.of())))
                .isEqualTo(ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);
    }

    @Test
    void shouldRejectDisabledFeatureBeforeCheckingLimits() {
        assertThat(failure(configuration(false, TOO_SMALL, EnumSet.complementOf(
                EnumSet.of(Feature.INTERNATIONAL_SHIPPING)))))
                .isEqualTo(ErrorCode.INTERNATIONAL_SHIPPING_NOT_ENABLED);
    }

    @Test
    void shouldRejectShipmentOverLimits() {
        assertThat(failure(configuration(false, TOO_SMALL, ALL_FEATURES)))
                .isEqualTo(ErrorCode.SHIPMENT_EXTENDED_LIMITATIONS);
    }

    private ErrorCode failure(final OperatorShipmentConfiguration configuration) {
        return this.service.validate(command(), configuration).getFailure();
    }

    private ShipmentCreateCommand command() {
        final ShipmentCreateCommand command = new ShipmentCreateCommand(party("Berlin", "10115"),
                party("Katowice", "40-001"), ShipmentPriority.MEDIUM);
        command.setDimensions(new Dimensions(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, LengthUnit.CM));
        command.setWeight(new Weight(new BigDecimal("5"), WeightUnit.KG));
        return command;
    }

    private Party party(final String city, final String postalCode) {
        return Party.builder().firstName("Jan").lastName("Kowalski").email("jan@example.com")
                .telephoneNumber("123456789").city(city).postalCode(postalCode).street("Mariacka 1").build();
    }

    private OperatorShipmentConfiguration configuration(final boolean requireSenderReference,
                                                        final ShipmentLimits limits, final Set<Feature> features) {
        return configuration(new ShipmentValidationRules(true, true, requireSenderReference, true), limits, features);
    }

    private OperatorShipmentConfiguration configuration(final ShipmentValidationRules rules,
                                                        final ShipmentLimits limits, final Set<Feature> features) {
        final OperatorShipmentConfiguration defaults = OperatorShipmentConfiguration.defaults();
        return new OperatorShipmentConfiguration(
                rules,
                defaults.labelSettings(), limits, defaults.workflowSettings(), defaults.trackingNumberRule(),
                defaults.notificationSettings(), defaults.paymentsEnabled(), features);
    }
}
