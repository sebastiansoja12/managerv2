package com.warehouse.deliveryreturn;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.primary.ReturnPickupLookupPortImpl;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLabelServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLookupServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.deliveryreturn.domain.vo.LabelParty;
import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.deliveryreturn.application.port.primary.result.ReturnPickupResult;
import com.warehouse.deliveryreturn.application.port.primary.command.ReturnPickupLookupCommand;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

class ReturnPickupLookupPortImplTest {

    private static final TrackingNumber SCANNED = new TrackingNumber("FTM-5Z");
    private static final ShipmentId ORIGINAL_ID = new ShipmentId(7L);
    private static final ShipmentId RETURN_ID = new ShipmentId(42L);
    private static final DeviceId DEVICE_ID = new DeviceId("TL:1");

    private final ShipmentIdentificationServicePort identification = mock(ShipmentIdentificationServicePort.class);
    private final ReturnLookupServicePort lookupPort = mock(ReturnLookupServicePort.class);
    private final ReturnLabelServicePort labelPort = mock(ReturnLabelServicePort.class);
    private final ReturnPickupLookupPortImpl port =
            new ReturnPickupLookupPortImpl(identification, lookupPort, labelPort);

    @Test
    void shouldRejectMalformedTokenWithoutCallingReturns() {
        assertThatThrownBy(() -> port.lookup(request(null, "12345")))
                .isInstanceOf(ReturnPickupLookupException.class)
                .hasFieldOrPropertyWithValue("failure", ReturnPickupLookupFailure.INVALID_TOKEN_FORMAT);

        verifyNoInteractions(identification, lookupPort, labelPort);
    }

    @Test
    void shouldTrimTokenBeforeLookup() {
        stubLookup();

        port.lookup(request(null, " 012345 "));

        verify(lookupPort).lookup(null, new ReturnToken("012345"), DEVICE_ID);
    }

    @Test
    void shouldLookUpByTokenOnlyWhenNoCodeScanned() {
        stubLookup();

        port.lookup(request(null, "123456"));

        verify(lookupPort).lookup(null, new ReturnToken("123456"), DEVICE_ID);
        verifyNoInteractions(identification);
    }

    @Test
    void shouldResolveOriginalWhenNewLabelScanned() {
        when(identification.identify(SCANNED)).thenReturn(Optional.of(
                new IdentifiedShipment(RETURN_ID, ShipmentStatus.PLANNED, ORIGINAL_ID)));
        stubLookup();

        port.lookup(request(SCANNED, "123456"));

        verify(lookupPort).lookup(ORIGINAL_ID, new ReturnToken("123456"), DEVICE_ID);
    }

    @Test
    void shouldReportNotFoundForUnknownScannedCode() {
        when(identification.identify(SCANNED)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> port.lookup(request(SCANNED, "123456")))
                .isInstanceOf(ReturnPickupLookupException.class)
                .hasFieldOrPropertyWithValue("failure", ReturnPickupLookupFailure.NOT_FOUND);

        verify(lookupPort, never()).lookup(any(), any(), any());
    }

    @Test
    void shouldBuildPickupWithLabel() {
        final ReturnLookupResult result = stubLookup();
        final ReturnLabel label = new ReturnLabel(new TrackingNumber("FTM-5"), new TrackingNumber("FTM-5Z"),
                new LabelParty("A B", "S 1", "00-001", "Warszawa", "PL"),
                new LabelParty("C D", "S 2", "00-002", "Krakow", "PL"));
        when(labelPort.label(result)).thenReturn(label);

        final ReturnPickupResult pickup = port.lookup(request(null, "123456"));

        assertThat(pickup).isEqualTo(new ReturnPickupResult(RETURN_ID, label));
    }

    private ReturnLookupResult stubLookup() {
        final ReturnLookupResult result = new ReturnLookupResult(ORIGINAL_ID, RETURN_ID);
        when(lookupPort.lookup(any(), any(), any())).thenReturn(result);
        return result;
    }

    private ReturnPickupLookupCommand request(final TrackingNumber scanned, final String token) {
        return new ReturnPickupLookupCommand(scanned, new ReturnToken(token), DEVICE_ID);
    }
}
