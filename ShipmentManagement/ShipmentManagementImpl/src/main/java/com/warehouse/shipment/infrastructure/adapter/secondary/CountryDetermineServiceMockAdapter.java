package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.shipment.application.port.secondary.CountryDetermineServicePort;
import com.warehouse.shipment.domain.vo.LocationInfo;
import com.warehouse.shipment.domain.vo.ShipmentCountry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CountryDetermineServiceMockAdapter implements CountryDetermineServicePort {

    private static final Logger log = LoggerFactory.getLogger(CountryDetermineServiceMockAdapter.class);


    @Override
    public ShipmentCountry determineCountry(final LocationInfo locationInfo) {
        return null;
    }
}
