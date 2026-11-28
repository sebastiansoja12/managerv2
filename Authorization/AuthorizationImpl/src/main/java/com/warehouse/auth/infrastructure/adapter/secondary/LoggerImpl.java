package com.warehouse.auth.infrastructure.adapter.secondary;

import java.util.Objects;

public class LoggerImpl implements Logger {

    private final org.slf4j.Logger logger;

    public LoggerImpl(final org.slf4j.Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger is marked non-null but is null");
    }

    @Override
    public void info(String format, Object... args) {
        logger.info(format, args);
    }
}
