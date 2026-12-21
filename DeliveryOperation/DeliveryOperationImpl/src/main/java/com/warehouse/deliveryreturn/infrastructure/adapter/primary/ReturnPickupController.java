package com.warehouse.deliveryreturn.infrastructure.adapter.primary;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.primary.ReturnPickupLookupPort;
import com.warehouse.deliveryreturn.domain.vo.LabelParty;
import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;
import com.warehouse.deliveryreturn.application.port.primary.result.ReturnPickupResult;
import com.warehouse.deliveryreturn.application.port.primary.command.ReturnPickupLookupCommand;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto.ErrorMessageDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto.LabelPartyDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto.ReturnLabelDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto.ReturnPickupDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto.ReturnPickupLookupRequestDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.dto.ShipmentIdDto;

@RestController
@RequestMapping("/terminal/returns")
@AccessUserControl
public class ReturnPickupController {

    private final ReturnPickupLookupPort returnPickupLookupPort;

    public ReturnPickupController(final ReturnPickupLookupPort returnPickupLookupPort) {
        this.returnPickupLookupPort = returnPickupLookupPort;
    }

    @PostMapping("/lookup")
    public ReturnPickupDto lookup(@RequestBody final ReturnPickupLookupRequestDto requestDto) {
        final TrackingNumber scannedTrackingNumber = requestDto.trackingNumber() == null
                || requestDto.trackingNumber().isBlank()
                ? null
                : new TrackingNumber(requestDto.trackingNumber().trim());
        final ReturnToken returnToken = new ReturnToken(requestDto.returnToken() == null ? "" : requestDto.returnToken());
        final DeviceId deviceId = requestDto.deviceId() == null || requestDto.deviceId().isBlank()
                ? null
                : new DeviceId(requestDto.deviceId().trim());
        final ReturnPickupResult returnPickup = returnPickupLookupPort.lookup(
                new ReturnPickupLookupCommand(scannedTrackingNumber, returnToken, deviceId));
        final ReturnLabel label = returnPickup.label();
        return new ReturnPickupDto(label.originalTrackingNumber().value(),
                new ShipmentIdDto(returnPickup.returnShipmentId().getValue()),
                label.returnTrackingNumber().value(),
                new ReturnLabelDto(partyDto(label.sender()), partyDto(label.recipient()),
                        label.returnTrackingNumber().value()));
    }

    @ExceptionHandler(ReturnPickupLookupException.class)
    public ResponseEntity<ErrorMessageDto> handle(final ReturnPickupLookupException exception) {
        return switch (exception.getFailure()) {
            case INVALID_TOKEN_FORMAT -> error(HttpStatus.BAD_REQUEST, "Token zwrotu musi mieć 6 cyfr.");
            case NOT_FOUND -> error(HttpStatus.NOT_FOUND, "Nie znaleziono zwrotu dla tej paczki i tokenu.");
            case ALREADY_COLLECTED -> error(HttpStatus.CONFLICT, "Ten zwrot został już odebrany.");
            case TOO_MANY_ATTEMPTS -> error(HttpStatus.TOO_MANY_REQUESTS,
                    "Zbyt wiele błędnych prób. Spróbuj ponownie za kilka minut.");
            case UNAVAILABLE -> error(HttpStatus.SERVICE_UNAVAILABLE, "Usługa zwrotów jest chwilowo niedostępna.");
        };
    }

    private ResponseEntity<ErrorMessageDto> error(final HttpStatus status, final String message) {
        return ResponseEntity.status(status).body(new ErrorMessageDto(message));
    }

    private LabelPartyDto partyDto(final LabelParty party) {
        return new LabelPartyDto(party.name(), party.street(), party.postalCode(), party.city(), party.countryCode());
    }
}
