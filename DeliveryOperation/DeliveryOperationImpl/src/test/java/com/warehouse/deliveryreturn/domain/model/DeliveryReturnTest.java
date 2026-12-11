package com.warehouse.deliveryreturn.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.exception.DeliveryReturnDetailsException;
import com.warehouse.deliveryreturn.domain.vo.ReturnCourier;
import com.warehouse.deliveryreturn.domain.vo.ReturnItemDetails;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponseDetails;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;

class DeliveryReturnTest {

    private static final ProcessId PROCESS_ID =
            new ProcessId(UUID.fromString("4f6e2a8c-1b3d-4c5e-9f70-0a1b2c3d4e5f"));

    private static final ReturnCourier ITEM_COURIER =
            new ReturnCourier(new DepartmentCode("KT2"), new SupplierCode("other-courier"));

    private static final ReturnShipmentIdentity IDENTITY =
            new ReturnShipmentIdentity(new ShipmentId(1L), new ShipmentId(77L));

    private final DeliveryReturnFactory factory = new DeliveryReturnFactory();

    @Test
    void shouldNotCreateReturnWithoutItems() {
        final List<ReturnItemDetails> noItems = List.of();

        assertThatThrownBy(() -> factory.create(PROCESS_ID, ProcessType.RETURN, ITEM_COURIER, noItems))
                .isInstanceOf(DeliveryReturnDetailsException.class);
    }

    @Test
    void shouldNotVerifyTokensBeforeShipmentsAreIdentified() {
        final DeliveryReturn deliveryReturn = deliveryReturn(null, "TN-1");

        assertThatThrownBy(() -> deliveryReturn.verifyTokens(request ->
                ReturnTokenValidationResult.valid(request.shipmentId()))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldNotReturnShipmentsBeforeTokensAreVerified() {
        final DeliveryReturn deliveryReturn = deliveryReturn(null, "TN-1");
        deliveryReturn.identifyShipments(trackingNumber -> Optional.of(IDENTITY));

        assertThatThrownBy(() -> deliveryReturn.returnShipments(identity ->
                ShipmentReturnResult.returned(identity.returnShipmentId(), new TrackingNumber("TN-1"))))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldKeepItemCourierWhenDeviceCourierIsUnknown() {
        final DeliveryReturn deliveryReturn = deliveryReturn(null, "TN-1");
        deliveryReturn.identifyShipments(trackingNumber -> Optional.of(IDENTITY));
        deliveryReturn.copyCourierFromDevice(true);
        deliveryReturn.verifyTokens(request -> ReturnTokenValidationResult.valid(request.shipmentId()));

        final List<DeliveryReturnResponseDetails> results = deliveryReturn.returnShipments(identity ->
                ShipmentReturnResult.failed("Not returned"));

        assertThat(results).extracting(result -> result.details().courier()).containsExactly(ITEM_COURIER);
    }

    @Test
    void shouldKeepItemOrderInResults() {
        final DeliveryReturn deliveryReturn = deliveryReturn(null, "TN-2", "TN-1", "TN-3");
        deliveryReturn.identifyShipments(trackingNumber -> Optional.of(IDENTITY));
        deliveryReturn.verifyTokens(request -> ReturnTokenValidationResult.valid(request.shipmentId()));

        final List<DeliveryReturnResponseDetails> results = deliveryReturn.returnShipments(identity ->
                ShipmentReturnResult.returned(identity.returnShipmentId(), new TrackingNumber("TN-NEW")));

        assertThat(results).extracting(result -> result.details().trackingNumber().value())
                .containsExactly("TN-2", "TN-1", "TN-3");
    }

    private DeliveryReturn deliveryReturn(final ReturnCourier deviceCourier, final String... trackingNumbers) {
        return factory.create(PROCESS_ID, ProcessType.RETURN, deviceCourier, List.of(trackingNumbers).stream()
                .map(trackingNumber -> new ReturnItemDetails(new TrackingNumber(trackingNumber), DeliveryStatus.RETURN,
                        ITEM_COURIER, new ReturnToken("123456")))
                .toList());
    }
}
