package com.warehouse.process.application.port.primary;

public interface InFlightProcessPort {

    void storeAbandoned();

    void storeAll();
}
