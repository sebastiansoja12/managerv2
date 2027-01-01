package com.warehouse.delivery.application.port.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.application.port.primary.command.RegisterRecipientSignatureCommand;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.port.secondary.SignatureRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.delivery.domain.enumeration.SignatureMethod;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Signature;

class DeliverySignaturePortImplTest {

    private static final SignatureId SIGNATURE_ID = new SignatureId(77L);

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final SignatureRepository signatureRepository = mock(SignatureRepository.class);
    private final DeliverySignaturePort deliverySignaturePort =
            new DeliverySignaturePortImpl(new DeliveryFinder(deliveryRepository), signatureRepository);

    @Test
    void shouldSaveSignatureOfRecipient() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(signedDelivery()));

        deliverySignaturePort.registerRecipientSignature(signed("drawing"));

        final ArgumentCaptor<Signature> saved = ArgumentCaptor.forClass(Signature.class);
        verify(signatureRepository).save(saved.capture());
        assertThat(saved.getValue().getSignatureId()).isEqualTo(SIGNATURE_ID);
        assertThat(saved.getValue().getSignerName()).isEqualTo("Anna");
        assertThat(saved.getValue().getSignatureMethod()).isEqualTo(SignatureMethod.HANDWRITTEN);
        assertThat(new String(saved.getValue().getSignature(), StandardCharsets.UTF_8)).isEqualTo("drawing");
    }

    @Test
    void shouldSaveSignatureWhenItIsNotRequired() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(shipmentDelivery()));

        deliverySignaturePort.registerRecipientSignature(signed("drawing"));

        final ArgumentCaptor<Signature> saved = ArgumentCaptor.forClass(Signature.class);
        verify(signatureRepository).save(saved.capture());
        assertThat(saved.getValue().getSignatureId()).isEqualTo(SIGNATURE_ID);
    }

    @Test
    void shouldRefuseMissingSignatureWhenItIsRequired() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(signedDelivery()));

        assertThatThrownBy(() -> deliverySignaturePort.registerRecipientSignature(unsigned()))
                .isInstanceOf(DeliveryModificationException.class)
                .hasMessage(DeliveryFailure.SIGNATURE_REQUIRED.message());

        verifyNoInteractions(signatureRepository);
    }

    @Test
    void shouldAcceptMissingSignatureWhenItIsNotRequired() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(shipmentDelivery()));

        deliverySignaturePort.registerRecipientSignature(unsigned());

        verifyNoInteractions(signatureRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void shouldRefuseSignatureWithoutContent(final String content) {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(signedDelivery()));

        assertThatThrownBy(() -> deliverySignaturePort.registerRecipientSignature(signed(content)))
                .isInstanceOf(DeliveryModificationException.class)
                .hasMessage(DeliveryFailure.SIGNATURE_CONTENT_REQUIRED.message());

        verifyNoInteractions(signatureRepository);
    }

    @Test
    void shouldRefuseSignatureWhenTargetHasNoDelivery() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of());

        assertThatThrownBy(() -> deliverySignaturePort.registerRecipientSignature(signed("drawing")))
                .isInstanceOf(DeliveryNotFoundException.class);

        verifyNoInteractions(signatureRepository);
    }

    private static RegisterRecipientSignatureCommand signed(final String content) {
        return new RegisterRecipientSignatureCommand(SHIPMENT, SIGNATURE_ID, "Anna", content);
    }

    private static RegisterRecipientSignatureCommand unsigned() {
        return new RegisterRecipientSignatureCommand(SHIPMENT, null, null, null);
    }
}
