package com.warehouse.qrcode.application.port.primary;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.qrcode.application.port.primary.result.ShipmentLabelDocument;
import com.warehouse.qrcode.application.port.secondary.LabelConfigurationServicePort;
import com.warehouse.qrcode.application.port.secondary.ShipmentServicePort;
import com.warehouse.qrcode.application.service.ShipmentLabelGenerator;
import com.warehouse.qrcode.application.service.ShipmentLabelGeneratorFactory;

public class QrCodePortImpl implements QrCodePort {

    private static final Logger log = LoggerFactory.getLogger(QrCodePortImpl.class);

    private final ShipmentServicePort shipmentServicePort;

    private final LabelConfigurationServicePort labelConfigurationServicePort;

    private final ShipmentLabelGeneratorFactory shipmentLabelGeneratorFactory;

    public QrCodePortImpl(final ShipmentServicePort shipmentServicePort,
                          final LabelConfigurationServicePort labelConfigurationServicePort,
                          final ShipmentLabelGeneratorFactory shipmentLabelGeneratorFactory) {
        this.shipmentServicePort = shipmentServicePort;
        this.labelConfigurationServicePort = labelConfigurationServicePort;
        this.shipmentLabelGeneratorFactory = shipmentLabelGeneratorFactory;
    }

    @Override
    public ShipmentLabelDocument exportShipment(final TrackingNumber trackingNumber) throws Exception {
        return exportShipment(shipmentServicePort.findShipmentId(trackingNumber));
    }

    @Override
    public ShipmentLabelDocument exportShipment(final ShipmentId shipmentId) throws Exception {
        log.info("Request label generate has been recorded for shipment: {}", shipmentId.getValue());
        final ShipmentLabelGenerator generator =
                shipmentLabelGeneratorFactory.forFormat(labelConfigurationServicePort.currentLabelFormat());
        final ByteArrayOutputStream content = new ByteArrayOutputStream();
        generator.generate(content, shipmentServicePort.find(shipmentId));
        final ShipmentLabelDocument document = ShipmentLabelDocument.of(shipmentId, LocalDateTime.now(),
                generator.fileExtension(), generator.contentType(), content.toByteArray());
        log.info("Label {} has been successfully generated with name: {}", generator.format(), document.fileName());
        return document;
    }
}
