package com.warehouse.qrcode.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.qrcode.domain.port.primary.QrCodePort;
import com.warehouse.qrcode.domain.vo.ShipmentId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;

@AccessUserControl
@RestController
@RequestMapping("/qrcodes")
public class QRCodeGeneratorController {

    private final QrCodePort qrCodePort;

    public QRCodeGeneratorController(final QrCodePort qrCodePort) {
        this.qrCodePort = qrCodePort;
    }

    @GetMapping("/tracking-numbers/{trackingNumber}")
    public void exportShipmentByTrackingNumberToPdf(HttpServletResponse response, @PathVariable String trackingNumber)
            throws Exception {
        qrCodePort.exportShipment(response, new TrackingNumber(trackingNumber));
    }

    @GetMapping("/{id}")
    public void exportShipmentByIdToPdf(HttpServletResponse response, @PathVariable Long id) throws Exception {
        final ShipmentId shipmentId = new ShipmentId(id);
        qrCodePort.exportShipment(response, shipmentId);
    }
}
