package com.warehouse.qrcode.infrastructure.adapter.primary.mapper;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.warehouse.qrcode.application.port.primary.result.ShipmentLabelDocument;

public class ShipmentLabelResponseMapper {

    public ResponseEntity<byte[]> map(final ShipmentLabelDocument document) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(document.fileName()).build().toString())
                .body(document.content());
    }
}
