package com.warehouse.shipment.infrastructure.adapter.secondary;

import java.util.Objects;

import com.warehouse.shipment.application.port.secondary.Logger;

public class LoggerImpl implements Logger {

    private final org.slf4j.Logger logger;

    public LoggerImpl(final org.slf4j.Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger is marked non-null but is null");
    }

    @Override
    public void info(final String format, final Object... args) {
        logger.info(format, args);
    }

    @Override
    public void warn(final String format, final Object... args) {
        logger.warn(format, args);
    }
}
