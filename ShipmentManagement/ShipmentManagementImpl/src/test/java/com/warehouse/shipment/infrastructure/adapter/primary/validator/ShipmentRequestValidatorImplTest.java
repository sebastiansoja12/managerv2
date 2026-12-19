package com.warehouse.shipment.infrastructure.adapter.primary.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.shipment.infrastructure.adapter.primary.api.DimensionsApi;
import com.warehouse.shipment.infrastructure.adapter.primary.api.LengthUnitDto;
import com.warehouse.shipment.infrastructure.adapter.primary.api.MoneyApi;
import com.warehouse.shipment.infrastructure.adapter.primary.api.PersonApi;
import com.warehouse.shipment.infrastructure.adapter.primary.api.ShipmentCreateRequestApi;
import com.warehouse.shipment.infrastructure.adapter.primary.api.WeightApi;
import com.warehouse.shipment.infrastructure.adapter.primary.api.WeightUnitDto;
import com.warehouse.shipment.infrastructure.adapter.primary.exception.ShipmentValidationException;

class ShipmentRequestValidatorImplTest {

    private static final PersonApi VALID_PERSON = new PersonApi("Jan", "Kowalski", "jan@example.com", "123456789",
            "Katowice", "40-001", "Mariacka 1", CountryCode.PL);

    private final ShipmentRequestValidator validator = new ShipmentRequestValidatorImpl();

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.01", "100"})
    void shouldAcceptNonNegativeDeclaredValue(final String amount) {
        assertThatCode(() -> this.validator.validateRequest(
                request(VALID_PERSON, VALID_PERSON, new MoneyApi(new BigDecimal(amount), "PLN"))))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectNegativeDeclaredValue() {
        assertThat(validationErrors(
                request(VALID_PERSON, VALID_PERSON, new MoneyApi(new BigDecimal("-0.01"), "PLN"))))
                .containsExactly("Invalid declared value");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldRejectBlankSenderFields(final String value) {
        assertBlankFieldsRejected(request(personWithAll(value), VALID_PERSON, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldRejectBlankRecipientFields(final String value) {
        assertBlankFieldsRejected(request(VALID_PERSON, personWithAll(value), null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldRejectBlankCustomerReference(final String customerReference) {
        assertThat(validationErrors(requestWithCustomerReference(customerReference)))
                .containsExactly("Customer reference cannot be blank");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "ZAM-123")
    void shouldAcceptMissingOrProvidedCustomerReference(final String customerReference) {
        assertThatCode(() -> this.validator.validateRequest(requestWithCustomerReference(customerReference)))
                .doesNotThrowAnyException();
    }

    private void assertBlankFieldsRejected(final ShipmentCreateRequestApi request) {
        assertThat(validationErrors(request)).containsExactlyInAnyOrder(
                "First name is required",
                "Last name is required",
                "Email is required",
                "Telephone number for sender/recipient is required",
                "City is required",
                "Street is required",
                "Postal code is required");
    }

    private List<String> validationErrors(final ShipmentCreateRequestApi request) {
        final ShipmentValidationException exception = catchThrowableOfType(
                () -> this.validator.validateRequest(request), ShipmentValidationException.class);
        assertThat(exception).isNotNull();
        return exception.getValidationErrors();
    }

    private PersonApi personWithAll(final String value) {
        return new PersonApi(value, value, value, value, value, value, value, CountryCode.PL);
    }

    private ShipmentCreateRequestApi request(final PersonApi sender, final PersonApi recipient,
                                             final MoneyApi declaredValue) {
        return request(sender, recipient, declaredValue, null);
    }

    private ShipmentCreateRequestApi requestWithCustomerReference(final String customerReference) {
        return request(VALID_PERSON, VALID_PERSON, null, customerReference);
    }

    private ShipmentCreateRequestApi request(final PersonApi sender, final PersonApi recipient,
                                             final MoneyApi declaredValue, final String customerReference) {
        return new ShipmentCreateRequestApi(sender, recipient,
                new DimensionsApi(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, LengthUnitDto.CM),
                new WeightApi(BigDecimal.ONE, WeightUnitDto.KG), null, declaredValue, customerReference, null, null, null,
                null, null, null, null, null);
    }
}
