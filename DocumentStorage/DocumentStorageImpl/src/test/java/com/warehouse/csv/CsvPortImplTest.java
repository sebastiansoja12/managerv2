package com.warehouse.csv;

import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;

import com.itextpdf.text.DocumentException;
import com.warehouse.csv.domain.port.primary.CsvPortImpl;
import com.warehouse.csv.domain.port.secondary.ShipmentServicePort;
import com.warehouse.csv.domain.service.CsvExporterService;
import com.warehouse.csv.domain.service.CsvExporterServiceImpl;
import com.warehouse.csv.domain.vo.ParcelCsv;

@ExtendWith(MockitoExtension.class)
public class CsvPortImplTest {


    @Mock
    private ShipmentServicePort shipmentServicePort;

    private CsvPortImpl csvPort;

    @BeforeEach
    void setup() {
        final CsvExporterService csvExporterService = new CsvExporterServiceImpl(shipmentServicePort);
        csvPort = new CsvPortImpl(csvExporterService, shipmentServicePort);
    }

    @Test
    void shouldGenerateCSVFile() throws DocumentException, IOException {
        // given
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final Long parcelId = 1L;
        when(shipmentServicePort.find(parcelId)).thenReturn(buildParcel());
        // when
        csvPort.exportToCSV(response, parcelId);
        // then
        verify(shipmentServicePort, atLeast(1)).find(parcelId);
    }

    private ParcelCsv buildParcel() {
        return ParcelCsv.builder()
                .shipmentId(1L)
                .build();
    }
}
