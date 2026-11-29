package com.warehouse.csv.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.auth.AccessUserControl;
import com.itextpdf.text.DocumentException;
import com.warehouse.csv.domain.port.primary.CsvPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@AccessUserControl
@RestController
@RequestMapping("/csv")
public class CsvController {

    private final CsvPort csvPort;

    public CsvController(final CsvPort csvPort) {
        this.csvPort = csvPort;
    }

    @GetMapping("/tracking-numbers/{trackingNumber}")
    public void generateLabelByTrackingNumber(HttpServletResponse response, @PathVariable String trackingNumber)
            throws DocumentException, IOException {
        csvPort.exportToCSV(response, new TrackingNumber(trackingNumber));
    }

    @GetMapping("/{parcelId}")
	public void generateLabel(HttpServletResponse response, @PathVariable Long parcelId)
			throws DocumentException, IOException {
        csvPort.exportToCSV(response, parcelId);
    }
}
