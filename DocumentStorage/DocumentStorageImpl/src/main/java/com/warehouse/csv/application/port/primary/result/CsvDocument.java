package com.warehouse.csv.application.port.primary.result;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Objects;

import com.warehouse.commonassets.identificator.ShipmentId;

public record CsvDocument(String fileName, String contentType, byte[] content) {

    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static final String CONTENT_TYPE = "text/csv; charset=UTF-8";

    public static CsvDocument of(final ShipmentId shipmentId, final LocalDateTime generatedAt, final byte[] content) {
        return new CsvDocument(shipmentId.getValue() + "_" + generatedAt.format(FILE_DATE_FORMATTER) + ".csv",
                CONTENT_TYPE, content);
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof CsvDocument other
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
        return "CsvDocument(fileName=" + fileName + ", contentType=" + contentType + ", size=" + content.length + ")";
    }
}
