package com.warehouse.commonassets.enumeration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContentFormatTest {

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {
            "'<shipment/>', NULL, XML",
            "'  {\"id\":1}', NULL, JSON",
            "'[1,2]', NULL, JSON",
            "'ShipmentRequest{id=1}', NULL, TEXT",
            "NULL, '<response/>', XML",
            "'  ', '{\"ok\":true}', JSON"
    })
    void shouldDetectFormatFromRequestFirstThenResponse(final String request,
                                                        final String response,
                                                        final ContentFormat expected) {
        assertEquals(expected, ContentFormat.of(request, response));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {"NULL, NULL", "'', ' '"})
    void shouldReturnNullWhenThereIsNoContent(final String request, final String response) {
        assertNull(ContentFormat.of(request, response));
    }
}
