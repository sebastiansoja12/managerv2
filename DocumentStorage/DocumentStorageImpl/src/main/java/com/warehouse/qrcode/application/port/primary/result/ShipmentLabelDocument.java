package com.warehouse.qrcode.application.port.primary.result;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Objects;

import com.warehouse.commonassets.identificator.ShipmentId;

public record ShipmentLabelDocument(String fileName, String contentType, byte[] content) {

    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static ShipmentLabelDocument of(final ShipmentId shipmentId, final LocalDateTime generatedAt,
                                           final String fileExtension, final String contentType,
                                           final byte[] content) {
        return new ShipmentLabelDocument(
                shipmentId.getValue() + "_" + generatedAt.format(FILE_DATE_FORMATTER) + "." + fileExtension,
                contentType, content);
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof ShipmentLabelDocument other
                && Objects.equals(fileName, other.fileName)
                && Objects.equals(contentType, other.contentType)
                && Arrays.equals(content, other.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, contentType, Arrays.hashCode(content));
    }

    @Override
    public String toString() {
        return "ShipmentLabelDocument(fileName=" + fileName + ", contentType=" + contentType
                + ", size=" + content.length + ")";
    }
}
