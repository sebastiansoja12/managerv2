package com.warehouse.csv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.csv.application.port.primary.CsvPortImpl;
import com.warehouse.csv.application.port.primary.result.CsvDocument;
import com.warehouse.csv.application.port.secondary.ShipmentServicePort;
import com.warehouse.csv.application.service.CsvExporterServiceImpl;
import com.warehouse.csv.domain.vo.ShipmentCsv;

@ExtendWith(MockitoExtension.class)
class CsvPortImplTest {

    @Mock
    private ShipmentServicePort shipmentServicePort;

    private CsvPortImpl csvPort;

    @BeforeEach
    void setup() {
        csvPort = new CsvPortImpl(new CsvExporterServiceImpl(), shipmentServicePort);
    }

    @Test
    void shouldExportShipmentToCsv() {
        final ShipmentId shipmentId = new ShipmentId(1L);
        when(shipmentServicePort.find(shipmentId)).thenReturn(shipmentCsv(shipmentId));

        final CsvDocument document = csvPort.export(shipmentId);

        assertThat(document.fileName()).startsWith("1_").endsWith(".csv");
        assertThat(document.contentType()).isEqualTo("text/csv; charset=UTF-8");
        assertThat(new String(document.content(), StandardCharsets.UTF_8))
                .startsWith("Kod przesylki;")
                .contains("1;Jan;Kowalski;111;Anna;Nowak;222;Kraków;Floriańska 2;anna@test.pl");
    }

    @Test
    void shouldExportShipmentFoundByTrackingNumber() {
        final ShipmentId shipmentId = new ShipmentId(2L);
        final TrackingNumber trackingNumber = new TrackingNumber("INP000000002");
        when(shipmentServicePort.findShipmentId(trackingNumber)).thenReturn(shipmentId);
        when(shipmentServicePort.find(shipmentId)).thenReturn(shipmentCsv(shipmentId));

        assertThat(csvPort.export(trackingNumber).fileName()).startsWith("2_");
    }

    private ShipmentCsv shipmentCsv(final ShipmentId shipmentId) {
        return ShipmentCsv.builder()
                .shipmentId(shipmentId)
                .firstName("Jan")
                .lastName("Kowalski")
                .senderTelephoneNumber("111")
                .recipientFirstName("Anna")
                .recipientLastName("Nowak")
                .recipientTelephoneNumber("222")
                .recipientCity("Kraków")
                .recipientStreet("Floriańska 2")
                .recipientEmail("anna@test.pl")
                .build();
    }
}
