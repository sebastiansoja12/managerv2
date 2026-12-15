package com.warehouse.csv.infrastructure.adapter.primary;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.csv.application.port.primary.CsvPort;
import com.warehouse.csv.infrastructure.adapter.primary.mapper.CsvResponseMapper;

@AccessUserControl
@RestController
@RequestMapping("/csv")
public class CsvController {

    private final CsvPort csvPort;

    private final CsvResponseMapper responseMapper = new CsvResponseMapper();

    public CsvController(final CsvPort csvPort) {
        this.csvPort = csvPort;
    }

    @GetMapping("/tracking-numbers/{trackingNumber}")
    public ResponseEntity<byte[]> exportByTrackingNumber(@PathVariable final String trackingNumber) {
        return responseMapper.map(csvPort.export(new TrackingNumber(trackingNumber)));
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<byte[]> exportByShipmentId(@PathVariable final Long shipmentId) {
        return responseMapper.map(csvPort.export(new ShipmentId(shipmentId)));
    }
}
