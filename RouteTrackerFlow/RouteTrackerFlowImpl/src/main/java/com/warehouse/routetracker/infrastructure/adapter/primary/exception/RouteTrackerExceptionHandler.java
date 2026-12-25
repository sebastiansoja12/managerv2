package com.warehouse.routetracker.infrastructure.adapter.primary.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.warehouse.routetracker.domain.exception.RouteLogNotFoundException;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ErrorResponseDto;

@RestControllerAdvice
public class RouteTrackerExceptionHandler {

    @ExceptionHandler(RouteLogNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handle(final RouteLogNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponseDto(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(),
                        exception.getMessage()));
    }
}
