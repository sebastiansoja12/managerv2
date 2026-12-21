package com.warehouse.qrcode.infrastructure.adapter.primary;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.qrcode.application.port.primary.QrCodePort;
import com.warehouse.qrcode.infrastructure.adapter.primary.mapper.ShipmentLabelResponseMapper;

@AccessUserControl
@RestController
@RequestMapping("/qrcodes")
public class QRCodeGeneratorController {

    private final QrCodePort qrCodePort;

    private final ShipmentLabelResponseMapper responseMapper = new ShipmentLabelResponseMapper();

    public QRCodeGeneratorController(final QrCodePort qrCodePort) {
        this.qrCodePort = qrCodePort;
    }

    @GetMapping("/tracking-numbers/{trackingNumber}")
    public ResponseEntity<byte[]> exportShipmentByTrackingNumber(@PathVariable final String trackingNumber)
            throws Exception {
        return responseMapper.map(qrCodePort.exportShipment(new TrackingNumber(trackingNumber)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> exportShipmentById(@PathVariable final Long id) throws Exception {
        return responseMapper.map(qrCodePort.exportShipment(new ShipmentId(id)));
    }
}
