package com.warehouse.deliveryreturn.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.primary.ReturnPickupLookupPort;
import com.warehouse.deliveryreturn.domain.vo.LabelParty;
import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;
import com.warehouse.deliveryreturn.application.port.primary.result.ReturnPickupResult;
import com.warehouse.deliveryreturn.application.port.primary.command.ReturnPickupLookupCommand;

class ReturnPickupControllerTest {

    private static final String BODY = "{\"trackingNumber\":\"FTM-5\",\"returnToken\":\"123456\",\"deviceId\":\"TL:1\"}";

    private final ReturnPickupLookupPort lookupPort = mock(ReturnPickupLookupPort.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ReturnPickupController(lookupPort)).build();

    @Test
    void shouldReturnPickupWithBarcodeEqualToReturnTrackingNumber() throws Exception {
        when(lookupPort.lookup(any())).thenReturn(new ReturnPickupResult(new ShipmentId(42L),
                new ReturnLabel(new TrackingNumber("FTM-5"), new TrackingNumber("FTM-5Z"),
                        new LabelParty("A B", "S 1", "00-001", "Warszawa", "PL"),
                        new LabelParty("C D", "S 2", "00-002", "Krakow", "PL"))));

        mockMvc.perform(post("/terminal/returns/lookup").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalTrackingNumber").value("FTM-5"))
                .andExpect(jsonPath("$.returnShipmentId.value").value(42))
                .andExpect(jsonPath("$.returnTrackingNumber").value("FTM-5Z"))
                .andExpect(jsonPath("$.label.barcodeValue").value("FTM-5Z"))
                .andExpect(jsonPath("$.label.sender.name").value("A B"))
                .andExpect(jsonPath("$.label.recipient.city").value("Krakow"));
    }

    @Test
    void shouldPassNullDeviceIdWhenBlank() throws Exception {
        when(lookupPort.lookup(any())).thenThrow(new ReturnPickupLookupException(ReturnPickupLookupFailure.NOT_FOUND));

        mockMvc.perform(post("/terminal/returns/lookup").contentType(MediaType.APPLICATION_JSON)
                .content("{\"trackingNumber\":null,\"returnToken\":\"123456\",\"deviceId\":\" \"}"))
                .andExpect(status().isNotFound());

        final ArgumentCaptor<ReturnPickupLookupCommand> captor = ArgumentCaptor.forClass(ReturnPickupLookupCommand.class);
        verify(lookupPort).lookup(captor.capture());
        assertThat(captor.getValue().deviceId()).isNull();
    }

    @Test
    void shouldAnswer400ForInvalidTokenFormat() throws Exception {
        expectFailure(ReturnPickupLookupFailure.INVALID_TOKEN_FORMAT, 400, "Token zwrotu musi mieć 6 cyfr.");
    }

    @Test
    void shouldAnswer404WhenReturnNotFound() throws Exception {
        expectFailure(ReturnPickupLookupFailure.NOT_FOUND, 404, "Nie znaleziono zwrotu dla tej paczki i tokenu.");
    }

    @Test
    void shouldAnswer409WhenAlreadyCollected() throws Exception {
        expectFailure(ReturnPickupLookupFailure.ALREADY_COLLECTED, 409, "Ten zwrot został już odebrany.");
    }

    @Test
    void shouldAnswer429WhenTooManyAttempts() throws Exception {
        expectFailure(ReturnPickupLookupFailure.TOO_MANY_ATTEMPTS, 429,
                "Zbyt wiele błędnych prób. Spróbuj ponownie za kilka minut.");
    }

    @Test
    void shouldAnswer503WhenUnavailable() throws Exception {
        expectFailure(ReturnPickupLookupFailure.UNAVAILABLE, 503, "Usługa zwrotów jest chwilowo niedostępna.");
    }

    private void expectFailure(final ReturnPickupLookupFailure failure, final int status, final String message)
            throws Exception {
        when(lookupPort.lookup(any())).thenThrow(new ReturnPickupLookupException(failure));

        mockMvc.perform(post("/terminal/returns/lookup").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.message").value(message));
    }
}
