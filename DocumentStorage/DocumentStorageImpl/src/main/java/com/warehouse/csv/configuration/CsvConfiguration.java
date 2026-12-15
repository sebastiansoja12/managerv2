package com.warehouse.csv.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.csv.application.port.primary.CsvPort;
import com.warehouse.csv.application.port.primary.CsvPortImpl;
import com.warehouse.csv.application.port.secondary.ShipmentServicePort;
import com.warehouse.csv.application.service.CsvExporterService;
import com.warehouse.csv.application.service.CsvExporterServiceImpl;
import com.warehouse.csv.infrastructure.adapter.secondary.ShipmentServiceAdapter;
import com.warehouse.shipment.infrastructure.ShipmentApiService;

@Configuration
public class CsvConfiguration {

    @Bean
    public CsvPort csvPort(final CsvExporterService csvExporterService,
                           final ShipmentServicePort shipmentServicePort) {
        return new CsvPortImpl(csvExporterService, shipmentServicePort);
    }

    @Bean
    public CsvExporterService csvExporterService() {
        return new CsvExporterServiceImpl();
    }

    @Bean("csv.shipmentServicePort")
    public ShipmentServicePort csvShipmentServicePort(final ShipmentApiService shipmentApiService) {
        return new ShipmentServiceAdapter(shipmentApiService);
    }
}
