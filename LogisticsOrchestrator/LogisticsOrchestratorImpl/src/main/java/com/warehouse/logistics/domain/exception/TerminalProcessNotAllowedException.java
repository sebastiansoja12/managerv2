package com.warehouse.logistics.domain.exception;

public class TerminalProcessNotAllowedException extends RuntimeException {

    public TerminalProcessNotAllowedException(final String message) {
        super(message);
    }
}
