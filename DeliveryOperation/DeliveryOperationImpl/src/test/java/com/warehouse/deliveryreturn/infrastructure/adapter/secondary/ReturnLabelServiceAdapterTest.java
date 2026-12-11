package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.domain.vo.LabelParty;
import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;

class ReturnLabelServiceAdapterTest {

    private static final ShipmentId ORIGINAL_SHIPMENT_ID = new ShipmentId(1L);
    private static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(77L);
    private static final ReturnLookupResult LOOKUP_RESULT = new ReturnLookupResult(ORIGINAL_SHIPMENT_ID,
            RETURN_SHIPMENT_ID);
    private static final ShipmentPartyDto SENDER = new ShipmentPartyDto("Jan", "Kowalski", "jan@example.com",
            "500100100", "Katowice", "40-001", "Mariacka 1", "PL");
    private static final ShipmentPartyDto RECIPIENT = new ShipmentPartyDto("Anna", "Nowak", "anna@example.com",
            "500200200", "Krakow", "30-001", "Rynek 2", "PL");

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final ReturnLabelServiceAdapter adapter = new ReturnLabelServiceAdapter(shipmentApiService);

    @Test
    void shouldBuildLabelWithOriginalTrackingNumberAndUnswappedParties() {
        when(shipmentApiService.getShipmentDocument(RETURN_SHIPMENT_ID)).thenReturn(document(SENDER, RECIPIENT));
        when(shipmentApiService.findTrackingNumbers(List.of(ORIGINAL_SHIPMENT_ID)))
                .thenReturn(Map.of(ORIGINAL_SHIPMENT_ID, new TrackingNumber("TN-1")));

        final ReturnLabel label = adapter.label(LOOKUP_RESULT);

        assertThat(label.originalTrackingNumber()).isEqualTo(new TrackingNumber("TN-1"));
        assertThat(label.returnTrackingNumber()).isEqualTo(new TrackingNumber("RET-77"));
        assertThat(label.sender()).isEqualTo(new LabelParty("Jan Kowalski", "Mariacka 1", "40-001", "Katowice",
                "PL"));
        assertThat(label.recipient()).isEqualTo(new LabelParty("Anna Nowak", "Rynek 2", "30-001", "Krakow", "PL"));
    }

    @Test
    void shouldJoinOnlyPresentNameParts() {
        when(shipmentApiService.getShipmentDocument(RETURN_SHIPMENT_ID)).thenReturn(document(
                new ShipmentPartyDto(null, "Kowalski", null, null, "Katowice", "40-001", "Mariacka 1", "PL"),
                new ShipmentPartyDto(null, " ", null, null, "Krakow", "30-001", "Rynek 2", "PL")));
        when(shipmentApiService.findTrackingNumbers(List.of(ORIGINAL_SHIPMENT_ID)))
                .thenReturn(Map.of(ORIGINAL_SHIPMENT_ID, new TrackingNumber("TN-1")));

        final ReturnLabel label = adapter.label(LOOKUP_RESULT);

        assertThat(label.sender().name()).isEqualTo("Kowalski");
        assertThat(label.recipient().name()).isEmpty();
    }

    @Test
    void shouldReportUnavailableWhenOriginalTrackingNumberIsMissing() {
        when(shipmentApiService.getShipmentDocument(RETURN_SHIPMENT_ID)).thenReturn(document(SENDER, RECIPIENT));
        when(shipmentApiService.findTrackingNumbers(List.of(ORIGINAL_SHIPMENT_ID))).thenReturn(Map.of());

        final Throwable thrown = catchThrowable(() -> adapter.label(LOOKUP_RESULT));

        assertThat(thrown).isInstanceOf(ReturnPickupLookupException.class);
        assertThat(((ReturnPickupLookupException) thrown).getFailure())
                .isEqualTo(ReturnPickupLookupFailure.UNAVAILABLE);
    }

    @Test
    void shouldReportUnavailableWhenDocumentCannotBeLoaded() {
        when(shipmentApiService.getShipmentDocument(RETURN_SHIPMENT_ID))
                .thenThrow(new IllegalStateException("Shipment not found"));

        final Throwable thrown = catchThrowable(() -> adapter.label(LOOKUP_RESULT));

        assertThat(thrown).isInstanceOf(ReturnPickupLookupException.class);
        assertThat(((ReturnPickupLookupException) thrown).getFailure())
                .isEqualTo(ReturnPickupLookupFailure.UNAVAILABLE);
    }

    private ShipmentDocumentDto document(final ShipmentPartyDto sender, final ShipmentPartyDto recipient) {
        return new ShipmentDocumentDto(RETURN_SHIPMENT_ID, ORIGINAL_SHIPMENT_ID, null, "RET-77", null, sender,
                recipient, null, null, null);
    }
}
