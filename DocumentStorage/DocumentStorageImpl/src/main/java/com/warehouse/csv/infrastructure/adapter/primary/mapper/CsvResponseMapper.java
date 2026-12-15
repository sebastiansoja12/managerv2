package com.warehouse.csv.infrastructure.adapter.primary.mapper;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.warehouse.csv.application.port.primary.result.CsvDocument;

public class CsvResponseMapper {

    public ResponseEntity<byte[]> map(final CsvDocument document) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(document.fileName()).build().toString())
                .body(document.content());
    }
}
