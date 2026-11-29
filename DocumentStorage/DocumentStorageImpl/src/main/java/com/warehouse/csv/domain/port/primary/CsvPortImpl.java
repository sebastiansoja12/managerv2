package com.warehouse.csv.domain.port.primary;

import com.warehouse.csv.domain.port.secondary.ShipmentServicePort;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.itextpdf.text.DocumentException;
import com.warehouse.csv.domain.service.CsvExporterService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CsvPortImpl implements CsvPort {

    private static final Logger log = LoggerFactory.getLogger(CsvPortImpl.class);

    private final CsvExporterService exporterService;

    private final ShipmentServicePort shipmentServicePort;

    private final DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

    private final String headerKey = "Content-Disposition";

    private final String headerValue = "attachment; filename=%s_%s%s";

    private final String fileName = "%s_%s%s";

    public static final String CSV = ".csv";

    public CsvPortImpl(final CsvExporterService exporterService, final ShipmentServicePort shipmentServicePort) {
        this.exporterService = exporterService;
        this.shipmentServicePort = shipmentServicePort;
    }


    @Override
    public void exportToCSV(final HttpServletResponse response, final TrackingNumber trackingNumber)
            throws DocumentException, IOException {
        exportToCSV(response, shipmentServicePort.findShipmentId(trackingNumber));
    }

    @Override
    public void exportToCSV(HttpServletResponse response, Long id) throws DocumentException, IOException {
        log.info("Request CSV file generate has been recorded for shipment: {}", id);
        response.setContentType("text/csv");
        final String currentDateTime = dateFormatter.format(new Date());
        response.setHeader(headerKey, String.format(headerValue, id, currentDateTime, CSV));
        exporterService.exportToCSV(response, id);
        log.info("CSV file has been successfully generated with name: {}", String.format(fileName, id, currentDateTime,
                CSV));
    }
}
