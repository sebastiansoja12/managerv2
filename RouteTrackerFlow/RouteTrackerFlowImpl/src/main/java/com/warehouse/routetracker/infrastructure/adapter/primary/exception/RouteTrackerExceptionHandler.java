package com.warehouse.routetracker.infrastructure.adapter.primary.exception;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.warehouse.routetracker.domain.exception.RouteLogRecordNotFoundException;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ErrorResponseDto;

@RestControllerAdvice
public class RouteTrackerExceptionHandler {

    @ExceptionHandler(RouteLogRecordNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handle(final RouteLogRecordNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponseDto(LocalDateTime.now(ZoneId.systemDefault()), HttpStatus.NOT_FOUND.value(),
                        exception.getMessage()));
    }
}
