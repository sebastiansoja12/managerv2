package com.warehouse.csv.application.port.primary;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.csv.application.port.primary.result.CsvDocument;
import com.warehouse.csv.application.port.secondary.ShipmentServicePort;
import com.warehouse.csv.application.service.CsvExporterService;

public class CsvPortImpl implements CsvPort {

    private static final Logger log = LoggerFactory.getLogger(CsvPortImpl.class);

    private final CsvExporterService exporterService;

    private final ShipmentServicePort shipmentServicePort;

    public CsvPortImpl(final CsvExporterService exporterService, final ShipmentServicePort shipmentServicePort) {
        this.exporterService = exporterService;
        this.shipmentServicePort = shipmentServicePort;
    }

    @Override
    public CsvDocument export(final TrackingNumber trackingNumber) {
        return export(shipmentServicePort.findShipmentId(trackingNumber));
    }

    @Override
    public CsvDocument export(final ShipmentId shipmentId) {
        log.info("Request CSV file generate has been recorded for shipment: {}", shipmentId.getValue());
        final CsvDocument document = CsvDocument.of(shipmentId, LocalDateTime.now(),
                exporterService.export(shipmentServicePort.find(shipmentId)));
        log.info("CSV file has been successfully generated with name: {}", document.fileName());
        return document;
    }
}
