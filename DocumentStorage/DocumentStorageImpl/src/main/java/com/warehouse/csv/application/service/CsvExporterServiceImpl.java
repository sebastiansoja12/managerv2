package com.warehouse.csv.application.service;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.supercsv.io.CsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import com.warehouse.csv.domain.vo.ShipmentCsv;

public class CsvExporterServiceImpl implements CsvExporterService {

    private static final String[] CSV_HEADER = {"Kod przesylki", "Imie nadawcy", "Nazwisko nadawcy",
            "Numer tel nadawcy", "Imie odbiorcy", "Nazwisko odbiorcy", "Numer tel odbiorcy", "Miasto", "Ulica",
            "Email"};

    private static final String[] NAME_MAPPING = {
            "shipmentIdValue",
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

    @Override
    public byte[] export(final ShipmentCsv shipmentCsv) {
        final StringWriter writer = new StringWriter();
        try (CsvBeanWriter csvWriter = new CsvBeanWriter(writer, CsvPreference.EXCEL_NORTH_EUROPE_PREFERENCE)) {
            csvWriter.writeHeader(CSV_HEADER);
            csvWriter.write(shipmentCsv, NAME_MAPPING);
        } catch (final IOException e) {
            throw new UncheckedIOException("CSV export failed", e);
        }
        return writer.toString().getBytes(StandardCharsets.UTF_8);
    }
}
