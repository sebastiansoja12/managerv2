package com.warehouse.geocoding.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.geocoding.api.AddressNotFoundException;
import com.warehouse.geocoding.domain.vo.Coordinates;
import com.warehouse.geocoding.domain.vo.GeocodingAddress;
import com.warehouse.geocoding.domain.vo.GeocodingConfig;
import com.warehouse.geocoding.infrastructure.adapter.secondary.exception.CoordinatesTechnicalException;

class GeolocationPositionStackClientServiceAdapterTest {

    private static final GeocodingAddress ADDRESS = new GeocodingAddress("Katowice", "Mariacka 1", "40-001");

    private static final GeocodingConfig CONFIG = new GeocodingConfig(GeocodingProvider.POSITION_STACK,
            "position-stack-key", "https://api.positionstack.com/v1/forward", null, null);

    private GeolocationPositionStackClientServiceAdapter adapter;

    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        final RestTemplate restTemplate = new RestTemplate();
        this.adapter = new GeolocationPositionStackClientServiceAdapter();
        this.adapter.setRestTemplate(restTemplate);
        this.server = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void shouldMapCoordinatesOfFoundAddress() {
        respondWith("{\"data\": [{\"latitude\": 50.25, \"longitude\": 19.02}]}");

        final Coordinates coordinates = this.adapter.obtainCoordinates(ADDRESS, CONFIG);

        assertThat(coordinates.lat()).isEqualTo(50.25);
        assertThat(coordinates.lon()).isEqualTo(19.02);
    }

    @Test
    void shouldReportAddressNotFoundWhenThereAreNoMatches() {
        respondWith("{\"data\": []}");

        assertThatThrownBy(() -> this.adapter.obtainCoordinates(ADDRESS, CONFIG))
                .isInstanceOf(AddressNotFoundException.class);
    }

    @Test
    void shouldReportTechnicalFailureWhenResponseHasNoData() {
        respondWith("{}");

        assertThatThrownBy(() -> this.adapter.obtainCoordinates(ADDRESS, CONFIG))
                .isInstanceOf(CoordinatesTechnicalException.class);
    }

    private void respondWith(final String response) {
        this.server.expect(anything()).andRespond(withSuccess(response, MediaType.APPLICATION_JSON));
    }
}
