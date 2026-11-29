package com.warehouse.csv.domain.service;

import java.io.IOException;

import com.warehouse.csv.domain.port.secondary.ShipmentServicePort;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import com.warehouse.csv.domain.vo.ParcelCsv;

import jakarta.servlet.http.HttpServletResponse;

public class CsvExporterServiceImpl implements CsvExporterService {

    private final ShipmentServicePort shipmentServicePort;

    public CsvExporterServiceImpl(final ShipmentServicePort shipmentServicePort) {
        this.shipmentServicePort = shipmentServicePort;
    }

    @Override
    public void exportToCSV(HttpServletResponse response, Long id) throws IOException {

        final ParcelCsv parcelCsv = shipmentServicePort.find(id);

        final CsvBeanWriter csvWriter = new CsvBeanWriter(response.getWriter(),
                CsvPreference.EXCEL_NORTH_EUROPE_PREFERENCE);

        final String[] csvHeader = {"Kod paczki", "Imie nadawcy", "Nazwisko nadawcy", "Numer tel nadawcy",
                "Imie odbiorcy", "Nazwisko odbiorcy", "Numer tel odbiorcy", "Miasto", "Ulica", "Email"};

        final String[] nameMapping = {
                "shipmentId",
                "firstName",
                "lastName",
                "senderTelephoneNumber",
                "recipientFirstName",
                "recipientLastName",
                "recipientTelephoneNumber",
                "recipientCity",
                "recipientStreet",
                "recipientEmail"
        };

        csvWriter.writeHeader(csvHeader);
        csvWriter.write(parcelCsv, nameMapping);

        csvWriter.close();

    }
}
