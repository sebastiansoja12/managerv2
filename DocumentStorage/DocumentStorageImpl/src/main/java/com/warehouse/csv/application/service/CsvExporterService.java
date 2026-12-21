package com.warehouse.csv.application.service;

import com.warehouse.csv.domain.vo.ShipmentCsv;

public interface CsvExporterService {

    byte[] export(ShipmentCsv shipmentCsv);
}
